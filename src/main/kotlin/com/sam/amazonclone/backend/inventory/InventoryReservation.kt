package com.sam.amazonclone.backend.inventory
import jakarta.persistence.*
import java.time.Instant


enum class ReservationStatus {
    RESERVED,
    RELEASED,
    COMMITTED,
    EXPIRED
}

@Entity
@Table(
    name = "inventory_reservations",
    uniqueConstraints = [
        UniqueConstraint(
            name = "uq_inventory_res_idempotency",
            columnNames = ["idempotency_key"]
        )
    ]
)
class InventoryReservation(

    @Id
    @Column(name = "reservation_id", length = 36)
    val reservationId: String,

    @Column(name = "product_id", nullable = false)
    val productId: Long,

    @Column(name = "quantity", nullable = false)
    val quantity: Int,

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 16)
    var status: ReservationStatus,

    @Column(name = "expires_at", nullable = false)
    val expiresAt: Instant,

    @Column(name = "idempotency_key", nullable = false, length = 128)
    val idempotencyKey: String,

    @Column(name = "created_at", nullable = false, updatable = false)
    val createdAt: Instant = Instant.now()
) {
    init {
        require(quantity > 0) { "Reservation quantity must be positive" }
    }
}
