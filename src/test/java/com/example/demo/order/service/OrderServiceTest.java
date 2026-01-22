package com.example.demo.order.service;

import com.example.demo.inventory.dto.InventoryResponse;
import com.example.demo.inventory.dto.InventoryUpdateRequest;
import com.example.demo.inventory.service.InventoryService;
import com.example.demo.order.dto.OrderRequest;
import com.example.demo.order.dto.OrderResponse;
import com.example.demo.order.entity.Order;
import com.example.demo.order.entity.OrderStatus;
import com.example.demo.order.repository.OrderRepository;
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
class OrderServiceTest {
    
    @Mock
    private OrderRepository orderRepository;
    
    @Mock
    private InventoryService inventoryService;
    
    @InjectMocks
    private OrderService orderService;
    
    private InventoryResponse mockInventoryResponse;
    
    @BeforeEach
    void setUp() {
        List<InventoryResponse.BatchInfo> batches = Arrays.asList(
                new InventoryResponse.BatchInfo(1L, 50, "2025-12-31"),
                new InventoryResponse.BatchInfo(2L, 30, "2026-03-15")
        );
        mockInventoryResponse = new InventoryResponse(1001L, "Laptop", batches);
    }
    
    @Test
    void testPlaceOrder_Success() {
        OrderRequest request = new OrderRequest(1001L, 20);
        List<Long> reservedBatchIds = Arrays.asList(1L);
        
        Order savedOrder = new Order();
        savedOrder.setOrderId(1L);
        savedOrder.setProductId(1001L);
        savedOrder.setProductName("Laptop");
        savedOrder.setQuantity(20);
        savedOrder.setStatus(OrderStatus.PLACED);
        savedOrder.setOrderDate(LocalDate.now());
        savedOrder.setReservedBatchIds("1");
        
        when(inventoryService.getInventoryByProductId(1001L)).thenReturn(mockInventoryResponse);
        when(inventoryService.reserveInventory(1001L, 20)).thenReturn(reservedBatchIds);
        when(orderRepository.save(any(Order.class))).thenReturn(savedOrder);
        doNothing().when(inventoryService).updateInventory(any(InventoryUpdateRequest.class));
        
        OrderResponse response = orderService.placeOrder(request);
        
        assertNotNull(response);
        assertEquals(1L, response.getOrderId());
        assertEquals(1001L, response.getProductId());
        assertEquals("Laptop", response.getProductName());
        assertEquals(20, response.getQuantity());
        assertEquals("PLACED", response.getStatus());
        assertEquals(1, response.getReservedFromBatchIds().size());
        assertEquals("Order placed. Inventory reserved.", response.getMessage());
        
        verify(inventoryService, times(1)).getInventoryByProductId(1001L);
        verify(inventoryService, times(1)).reserveInventory(1001L, 20);
        verify(orderRepository, times(1)).save(any(Order.class));
        verify(inventoryService, times(1)).updateInventory(any(InventoryUpdateRequest.class));
    }
    
    @Test
    void testPlaceOrder_InsufficientInventory() {
        OrderRequest request = new OrderRequest(1001L, 100);
        
        when(inventoryService.getInventoryByProductId(1001L)).thenReturn(mockInventoryResponse);
        
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            orderService.placeOrder(request);
        });
        
        assertTrue(exception.getMessage().contains("Insufficient inventory"));
        verify(inventoryService, times(1)).getInventoryByProductId(1001L);
        verify(orderRepository, never()).save(any(Order.class));
    }
    
    @Test
    void testPlaceOrder_MultipleBatches() {
        OrderRequest request = new OrderRequest(1001L, 70);
        List<Long> reservedBatchIds = Arrays.asList(1L, 2L);
        
        Order savedOrder = new Order();
        savedOrder.setOrderId(2L);
        savedOrder.setProductId(1001L);
        savedOrder.setProductName("Laptop");
        savedOrder.setQuantity(70);
        savedOrder.setStatus(OrderStatus.PLACED);
        savedOrder.setOrderDate(LocalDate.now());
        savedOrder.setReservedBatchIds("1,2");
        
        when(inventoryService.getInventoryByProductId(1001L)).thenReturn(mockInventoryResponse);
        when(inventoryService.reserveInventory(1001L, 70)).thenReturn(reservedBatchIds);
        when(orderRepository.save(any(Order.class))).thenReturn(savedOrder);
        doNothing().when(inventoryService).updateInventory(any(InventoryUpdateRequest.class));
        
        OrderResponse response = orderService.placeOrder(request);
        
        assertNotNull(response);
        assertEquals(2, response.getReservedFromBatchIds().size());
        assertTrue(response.getReservedFromBatchIds().contains(1L));
        assertTrue(response.getReservedFromBatchIds().contains(2L));
    }
}
