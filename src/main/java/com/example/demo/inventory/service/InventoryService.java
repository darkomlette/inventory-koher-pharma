package com.example.demo.inventory.service;

import com.example.demo.inventory.dto.InventoryResponse;
import com.example.demo.inventory.dto.InventoryUpdateRequest;
import com.example.demo.inventory.entity.InventoryBatch;
import com.example.demo.inventory.factory.InventoryHandler;
import com.example.demo.inventory.factory.InventoryHandlerFactory;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class InventoryService {
    
    private final InventoryHandlerFactory handlerFactory;
    
    public InventoryResponse getInventoryByProductId(Long productId) {
        InventoryHandler handler = handlerFactory.getDefaultHandler();
        List<InventoryBatch> batches = handler.getSortedBatches(productId);
        
        if (batches.isEmpty()) {
            throw new RuntimeException("Product not found: " + productId);
        }
        
        String productName = batches.get(0).getProductName();
        
        List<InventoryResponse.BatchInfo> batchInfos = batches.stream()
                .map(batch -> new InventoryResponse.BatchInfo(
                        batch.getBatchId(),
                        batch.getQuantity(),
                        batch.getExpiryDate().toString()
                ))
                .collect(Collectors.toList());
        
        return new InventoryResponse(productId, productName, batchInfos);
    }
    
    @Transactional
    public void updateInventory(InventoryUpdateRequest request) {
        InventoryHandler handler = handlerFactory.getDefaultHandler();
        handler.updateInventory(
                request.getProductId(),
                request.getQuantity(),
                request.getReservedFromBatchIds()
        );
    }
    
    public List<Long> reserveInventory(Long productId, Integer quantity) {
        InventoryHandler handler = handlerFactory.getDefaultHandler();
        return handler.reserveInventory(productId, quantity);
    }
}
