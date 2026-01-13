package com.sam.amazonclone.backend.inventory

import org.springframework.scheduling.annotation.Scheduled
import org.springframework.stereotype.Component
import java.time.Instant

@Component
class InventoryReservationSweeper(
    private val reservations: InventoryReservationRepository,
    private val inventoryService: InventoryService
) {
    @Scheduled(fixedDelay = 60_000) // every 60s
    fun sweepExpired() {
        val expired = reservations.findExpiredReserved(Instant.now())
        for (r in expired) {
            inventoryService.release(r.reservationId)
        }
    }
}
