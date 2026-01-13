package com.sam.amazonclone.backend.inventory

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import java.time.Instant

interface InventoryReservationRepository : JpaRepository<InventoryReservation, String> {
    fun findByIdempotencyKey(idempotencyKey: String): InventoryReservation?

    @Query("""
        select r from InventoryReservation r
        where r.status = 'RESERVED'
          and r.expiresAt <= :now
    """)
    fun findExpiredReserved(@Param("now") now: Instant): List<InventoryReservation>
}
