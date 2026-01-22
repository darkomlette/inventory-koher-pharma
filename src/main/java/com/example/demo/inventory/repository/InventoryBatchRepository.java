package com.example.demo.inventory.repository;

import com.example.demo.inventory.entity.InventoryBatch;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface InventoryBatchRepository extends JpaRepository<InventoryBatch, Long> {
    
    List<InventoryBatch> findByProductIdOrderByExpiryDateAsc(Long productId);
    
    List<InventoryBatch> findByProductId(Long productId);
}
