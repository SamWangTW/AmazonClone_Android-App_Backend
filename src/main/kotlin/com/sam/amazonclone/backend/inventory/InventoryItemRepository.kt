package com.sam.amazonclone.backend.inventory

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Lock
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import java.time.Instant
import jakarta.persistence.LockModeType

interface InventoryItemRepository : JpaRepository<InventoryItem, Long> {

    /**
     * Locks the inventory row to prevent race conditions
     * during reserve / release / commit.
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select i from InventoryItem i where i.productId = :pid")
    fun findByProductIdForUpdate(
        @Param("pid") productId: Long
    ): InventoryItem?
}


