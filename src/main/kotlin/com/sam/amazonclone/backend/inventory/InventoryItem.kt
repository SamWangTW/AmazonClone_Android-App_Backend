package com.sam.amazonclone.backend.inventory

import jakarta.persistence.*
import java.time.Instant

@Entity
@Table(name = "inventory")
class InventoryItem(

    @Id
    @Column(name = "product_id", nullable = false)
    val productId: Long,

    @Column(name = "on_hand", nullable = false)
    var onHand: Int = 0,

    @Column(name = "reserved", nullable = false)
    var reserved: Int = 0,

    @Column(name = "reorder_point", nullable = false)
    var reorderPoint: Int = 0,

    /**
     * Matches `version int not null default 0` in the DB and enables optimistic locking.
     */
    @Version
    @Column(name = "version", nullable = false)
    var version: Int = 0,

    /**
     * DB-managed timestamp (CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP)
     * We mark it non-insertable/non-updatable so Hibernate doesn't try to set it.
     */
    @Column(name = "updated_at", nullable = false, insertable = false, updatable = false)
    var updatedAt: Instant? = null
) {
    fun availableStock(): Int = onHand - reserved
}
