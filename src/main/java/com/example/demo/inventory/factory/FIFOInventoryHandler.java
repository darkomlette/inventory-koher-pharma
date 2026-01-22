package com.example.demo.inventory.factory;

import com.example.demo.inventory.entity.InventoryBatch;
import com.example.demo.inventory.repository.InventoryBatchRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
@RequiredArgsConstructor
public class FIFOInventoryHandler implements InventoryHandler {
    
    private final InventoryBatchRepository inventoryBatchRepository;
    
    @Override
    public List<InventoryBatch> getSortedBatches(Long productId) {
        return inventoryBatchRepository.findByProductIdOrderByExpiryDateAsc(productId);
    }
    
    @Override
    public List<Long> reserveInventory(Long productId, Integer quantity) {
        List<InventoryBatch> batches = getSortedBatches(productId);
        List<Long> reservedBatchIds = new ArrayList<>();
        int remainingQuantity = quantity;
        
        for (InventoryBatch batch : batches) {
            if (remainingQuantity <= 0) {
                break;
            }
            
            if (batch.getQuantity() > 0) {
                int toReserve = Math.min(batch.getQuantity(), remainingQuantity);
                remainingQuantity -= toReserve;
                reservedBatchIds.add(batch.getBatchId());
            }
        }
        
        if (remainingQuantity > 0) {
            throw new RuntimeException("Insufficient inventory for product: " + productId);
        }
        
        return reservedBatchIds;
    }
    
    @Override
    public void updateInventory(Long productId, Integer quantity, List<Long> batchIds) {
        int remainingQuantity = quantity;
        
        for (Long batchId : batchIds) {
            if (remainingQuantity <= 0) {
                break;
            }
            
            InventoryBatch batch = inventoryBatchRepository.findById(batchId)
                    .orElseThrow(() -> new RuntimeException("Batch not found: " + batchId));
            
            int toDeduct = Math.min(batch.getQuantity(), remainingQuantity);
            batch.setQuantity(batch.getQuantity() - toDeduct);
            remainingQuantity -= toDeduct;
            
            inventoryBatchRepository.save(batch);
        }
    }
    
    @Override
    public String getHandlerType() {
        return "FIFO";
    }
}
