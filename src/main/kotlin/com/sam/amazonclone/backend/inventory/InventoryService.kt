package com.sam.amazonclone.backend.inventory
import org.springframework.stereotype.Service
import java.time.Duration
import java.time.Instant
import java.util.UUID
import org.springframework.transaction.annotation.Transactional

class NotFound(msg: String) : RuntimeException(msg)
class BadRequest(msg: String) : RuntimeException(msg)
class Conflict(msg: String) : RuntimeException(msg)


@Service
class InventoryService(
    private val items: InventoryItemRepository,
    private val reservations: InventoryReservationRepository
) {
    private val defaultTtl: Duration = Duration.ofMinutes(15)

    @Transactional(readOnly = true)
    fun getInventory(productId: Long): InventoryView {
        val item = items.findById(productId).orElseThrow { NotFound("Unknown productId=$productId") }
        return InventoryView(
            productId = item.productId,
            totalStock = item.onHand,
            reservedStock = item.reserved,
            availableStock = item.onHand - item.reserved
        )
    }

    @Transactional
    fun reserve(req: ReserveRequest): ReserveResponse {
        if (req.quantity <= 0) throw BadRequest("quantity must be > 0")
        if (req.idempotencyKey.isBlank()) throw BadRequest("idempotencyKey is required")

        val existing = reservations.findByIdempotencyKey(req.idempotencyKey)
        if (existing != null) return existing.toResponse()

        val item = items.findByProductIdForUpdate(req.productId)
            ?: throw NotFound("Unknown productId=${req.productId}")

        val now = Instant.now()
        val expiresAt = now.plus(defaultTtl)

        val available = item.onHand - item.reserved
        if (available < req.quantity) {
            throw Conflict("Not enough stock. available=$available requested=${req.quantity}")
        }

        item.reserved += req.quantity
        items.save(item)

        val reservation = InventoryReservation(
            reservationId = UUID.randomUUID().toString(),
            productId = req.productId,
            quantity = req.quantity,
            status = ReservationStatus.RESERVED,
            expiresAt = expiresAt,
            idempotencyKey = req.idempotencyKey
        )
        reservations.save(reservation)

        return reservation.toResponse()
    }

    @Transactional
    fun release(reservationId: String) {
        val r = reservations.findById(reservationId).orElseThrow { NotFound("Unknown reservationId=$reservationId") }
        if (r.status != ReservationStatus.RESERVED) return

        val item = items.findByProductIdForUpdate(r.productId)
            ?: throw NotFound("Unknown productId=${r.productId}")

        if (item.reserved < r.quantity) {
            throw Conflict("Invariant violation: reserved=${item.reserved} < qty=${r.quantity}")
        }
        item.reserved -= r.quantity
        items.save(item)

        val now = Instant.now()
        r.status = if (r.expiresAt <= now) ReservationStatus.EXPIRED else ReservationStatus.RELEASED
        reservations.save(r)
    }

    @Transactional
    fun commit(reservationId: String) {
        val r = reservations.findById(reservationId).orElseThrow { NotFound("Unknown reservationId=$reservationId") }
        if (r.status != ReservationStatus.RESERVED) return

        val now = Instant.now()
        if (r.expiresAt <= now) {
            release(reservationId)
            throw Conflict("Reservation expired; cannot commit")
        }

        val item = items.findByProductIdForUpdate(r.productId)
            ?: throw NotFound("Unknown productId=${r.productId}")

        if (item.reserved < r.quantity) {
            throw Conflict("Invariant violation: reserved=${item.reserved} < qty=${r.quantity}")
        }
        if (item.onHand < r.quantity) {
            throw Conflict("Invariant violation: onHand=${item.onHand} < qty=${r.quantity}")
        }

        item.reserved -= r.quantity
        item.onHand -= r.quantity
        items.save(item)

        r.status = ReservationStatus.COMMITTED
        reservations.save(r)
    }

    private fun InventoryReservation.toResponse(): ReserveResponse =
        ReserveResponse(
            reservationId = reservationId,
            productId = productId,
            quantity = quantity,
            expiresAtEpochMs = expiresAt.toEpochMilli(),
            status = status
        )
}
