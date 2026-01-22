package com.example.demo.inventory.controller;

import com.example.demo.inventory.dto.InventoryResponse;
import com.example.demo.inventory.dto.InventoryUpdateRequest;
import com.example.demo.inventory.service.InventoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/inventory")
@RequiredArgsConstructor
@Tag(name = "Inventory Service", description = "Inventory management endpoints")
public class InventoryController {
    
    private final InventoryService inventoryService;
    
    @GetMapping("/{productId}")
    @Operation(summary = "Get inventory batches by product ID", 
               description = "Returns list of inventory batches sorted by expiry date")
    public ResponseEntity<InventoryResponse> getInventory(@PathVariable Long productId) {
        InventoryResponse response = inventoryService.getInventoryByProductId(productId);
        return ResponseEntity.ok(response);
    }
    
    @PostMapping("/update")
    @Operation(summary = "Update inventory", 
               description = "Updates inventory after an order is placed")
    public ResponseEntity<String> updateInventory(@RequestBody InventoryUpdateRequest request) {
        inventoryService.updateInventory(request);
        return ResponseEntity.ok("Inventory updated successfully");
    }
}
