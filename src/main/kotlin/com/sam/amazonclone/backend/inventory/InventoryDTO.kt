package com.sam.amazonclone.backend.inventory

data class InventoryView(
    val productId: Long,
    val totalStock: Int,
    val reservedStock: Int,
    val availableStock: Int
)

data class ReserveRequest(
    val productId: Long,
    val quantity: Int,
    val idempotencyKey: String
)

data class ReserveResponse(
    val reservationId: String,
    val productId: Long,
    val quantity: Int,
    val expiresAtEpochMs: Long,
    val status: ReservationStatus
)

data class ReleaseRequest(
    val reservationId: String
)

data class CommitRequest(
    val reservationId: String
)
