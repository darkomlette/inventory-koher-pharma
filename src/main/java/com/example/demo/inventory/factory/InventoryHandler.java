package com.example.demo.inventory.factory;

import com.example.demo.inventory.entity.InventoryBatch;

import java.util.List;

public interface InventoryHandler {
    
    List<InventoryBatch> getSortedBatches(Long productId);
    
    List<Long> reserveInventory(Long productId, Integer quantity);
    
    void updateInventory(Long productId, Integer quantity, List<Long> batchIds);
    
    String getHandlerType();
}
