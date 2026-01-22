package com.example.demo.inventory.service;

import com.example.demo.inventory.dto.InventoryResponse;
import com.example.demo.inventory.dto.InventoryUpdateRequest;
import com.example.demo.inventory.entity.InventoryBatch;
import com.example.demo.inventory.factory.InventoryHandler;
import com.example.demo.inventory.factory.InventoryHandlerFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class InventoryServiceTest {
    
    @Mock
    private InventoryHandlerFactory handlerFactory;
    
    @Mock
    private InventoryHandler inventoryHandler;
    
    @InjectMocks
    private InventoryService inventoryService;
    
    private List<InventoryBatch> mockBatches;
    
    @BeforeEach
    void setUp() {
        mockBatches = Arrays.asList(
                new InventoryBatch(1L, 1001L, "Laptop", 50, LocalDate.of(2025, 12, 31)),
                new InventoryBatch(2L, 1001L, "Laptop", 30, LocalDate.of(2026, 3, 15))
        );
    }
    
    @Test
    void testGetInventoryByProductId_Success() {
        when(handlerFactory.getDefaultHandler()).thenReturn(inventoryHandler);
        when(inventoryHandler.getSortedBatches(1001L)).thenReturn(mockBatches);
        
        InventoryResponse response = inventoryService.getInventoryByProductId(1001L);
        
        assertNotNull(response);
        assertEquals(1001L, response.getProductId());
        assertEquals("Laptop", response.getProductName());
        assertEquals(2, response.getBatches().size());
        assertEquals(50, response.getBatches().get(0).getQuantity());
        
        verify(handlerFactory, times(1)).getDefaultHandler();
        verify(inventoryHandler, times(1)).getSortedBatches(1001L);
    }
    
    @Test
    void testGetInventoryByProductId_ProductNotFound() {
        when(handlerFactory.getDefaultHandler()).thenReturn(inventoryHandler);
        when(inventoryHandler.getSortedBatches(9999L)).thenReturn(Arrays.asList());
        
        assertThrows(RuntimeException.class, () -> {
            inventoryService.getInventoryByProductId(9999L);
        });
    }
    
    @Test
    void testReserveInventory_Success() {
        List<Long> expectedBatchIds = Arrays.asList(1L, 2L);
        
        when(handlerFactory.getDefaultHandler()).thenReturn(inventoryHandler);
        when(inventoryHandler.reserveInventory(1001L, 70)).thenReturn(expectedBatchIds);
        
        List<Long> result = inventoryService.reserveInventory(1001L, 70);
        
        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals(expectedBatchIds, result);
        
        verify(inventoryHandler, times(1)).reserveInventory(1001L, 70);
    }
    
    @Test
    void testUpdateInventory_Success() {
        InventoryUpdateRequest request = new InventoryUpdateRequest(1001L, 20, Arrays.asList(1L));
        
        when(handlerFactory.getDefaultHandler()).thenReturn(inventoryHandler);
        doNothing().when(inventoryHandler).updateInventory(any(), any(), any());
        
        inventoryService.updateInventory(request);
        
        verify(inventoryHandler, times(1)).updateInventory(1001L, 20, Arrays.asList(1L));
    }
}
