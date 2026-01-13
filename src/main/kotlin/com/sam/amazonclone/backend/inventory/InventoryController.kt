package com.sam.amazonclone.backend.inventory

import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/inventory")
class InventoryController(
    private val inventoryService: InventoryService
) {

    @GetMapping("/{productId}")
    fun getInventory(@PathVariable productId: Long): InventoryView {
        return inventoryService.getInventory(productId)
    }

    @PostMapping("/reserve")
    fun reserve(@RequestBody req: ReserveRequest): ReserveResponse {
        return inventoryService.reserve(req)
    }

    @PostMapping("/release")
    fun release(@RequestBody req: ReleaseRequest): ResponseEntity<Void> {
        inventoryService.release(req.reservationId)
        return ResponseEntity.noContent().build()
    }

    @PostMapping("/commit")
    fun commit(@RequestBody req: CommitRequest): ResponseEntity<Void> {
        inventoryService.commit(req.reservationId)
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build()
    }
}
