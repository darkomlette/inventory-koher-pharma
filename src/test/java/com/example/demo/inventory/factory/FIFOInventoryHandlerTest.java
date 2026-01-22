package com.example.demo.inventory.factory;

import com.example.demo.inventory.entity.InventoryBatch;
import com.example.demo.inventory.repository.InventoryBatchRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FIFOInventoryHandlerTest {
    
    @Mock
    private InventoryBatchRepository inventoryBatchRepository;
    
    @InjectMocks
    private FIFOInventoryHandler fifoInventoryHandler;
    
    private List<InventoryBatch> mockBatches;
    
    @BeforeEach
    void setUp() {
        mockBatches = Arrays.asList(
                new InventoryBatch(1L, 1001L, "Laptop", 50, LocalDate.of(2025, 12, 31)),
                new InventoryBatch(2L, 1001L, "Laptop", 30, LocalDate.of(2026, 3, 15))
        );
    }
    
    @Test
    void testGetSortedBatches() {
        when(inventoryBatchRepository.findByProductIdOrderByExpiryDateAsc(1001L))
                .thenReturn(mockBatches);
        
        List<InventoryBatch> result = fifoInventoryHandler.getSortedBatches(1001L);
        
        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals(50, result.get(0).getQuantity());
        
        verify(inventoryBatchRepository, times(1)).findByProductIdOrderByExpiryDateAsc(1001L);
    }
    
    @Test
    void testReserveInventory_SingleBatch() {
        when(inventoryBatchRepository.findByProductIdOrderByExpiryDateAsc(1001L))
                .thenReturn(mockBatches);
        
        List<Long> result = fifoInventoryHandler.reserveInventory(1001L, 30);
        
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(1L, result.get(0));
    }
    
    @Test
    void testReserveInventory_MultipleBatches() {
        when(inventoryBatchRepository.findByProductIdOrderByExpiryDateAsc(1001L))
                .thenReturn(mockBatches);
        
        List<Long> result = fifoInventoryHandler.reserveInventory(1001L, 70);
        
        assertNotNull(result);
        assertEquals(2, result.size());
        assertTrue(result.contains(1L));
        assertTrue(result.contains(2L));
    }
    
    @Test
    void testReserveInventory_InsufficientStock() {
        when(inventoryBatchRepository.findByProductIdOrderByExpiryDateAsc(1001L))
                .thenReturn(mockBatches);
        
        assertThrows(RuntimeException.class, () -> {
            fifoInventoryHandler.reserveInventory(1001L, 100);
        });
    }
    
    @Test
    void testUpdateInventory_Success() {
        InventoryBatch batch = new InventoryBatch(1L, 1001L, "Laptop", 50, LocalDate.of(2025, 12, 31));
        
        when(inventoryBatchRepository.findById(1L)).thenReturn(Optional.of(batch));
        when(inventoryBatchRepository.save(any(InventoryBatch.class))).thenReturn(batch);
        
        fifoInventoryHandler.updateInventory(1001L, 20, Arrays.asList(1L));
        
        verify(inventoryBatchRepository, times(1)).findById(1L);
        verify(inventoryBatchRepository, times(1)).save(any(InventoryBatch.class));
        assertEquals(30, batch.getQuantity());
    }
    
    @Test
    void testGetHandlerType() {
        assertEquals("FIFO", fifoInventoryHandler.getHandlerType());
    }
}
