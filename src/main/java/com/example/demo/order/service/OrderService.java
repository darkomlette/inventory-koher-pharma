package com.example.demo.order.service;

import com.example.demo.inventory.dto.InventoryResponse;
import com.example.demo.inventory.service.InventoryService;
import com.example.demo.order.dto.OrderRequest;
import com.example.demo.order.dto.OrderResponse;
import com.example.demo.order.entity.Order;
import com.example.demo.order.entity.OrderStatus;
import com.example.demo.order.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class OrderService {
    
    private final OrderRepository orderRepository;
    private final InventoryService inventoryService;
    
    @Transactional
    public OrderResponse placeOrder(OrderRequest request) {
        InventoryResponse inventory = inventoryService.getInventoryByProductId(request.getProductId());
        
        int totalAvailable = inventory.getBatches().stream()
                .mapToInt(InventoryResponse.BatchInfo::getQuantity)
                .sum();
        
        if (totalAvailable < request.getQuantity()) {
            throw new RuntimeException("Insufficient inventory. Available: " + totalAvailable + 
                                     ", Requested: " + request.getQuantity());
        }
        
        List<Long> reservedBatchIds = inventoryService.reserveInventory(
                request.getProductId(), 
                request.getQuantity()
        );
        
        Order order = new Order();
        order.setProductId(request.getProductId());
        order.setProductName(inventory.getProductName());
        order.setQuantity(request.getQuantity());
        order.setStatus(OrderStatus.PLACED);
        order.setOrderDate(LocalDate.now());
        order.setReservedBatchIds(reservedBatchIds.stream()
                .map(String::valueOf)
                .collect(Collectors.joining(",")));
        
        Order savedOrder = orderRepository.save(order);
        
        com.example.demo.inventory.dto.InventoryUpdateRequest updateRequest = 
                new com.example.demo.inventory.dto.InventoryUpdateRequest(
                        request.getProductId(),
                        request.getQuantity(),
                        reservedBatchIds
                );
        inventoryService.updateInventory(updateRequest);
        
        return new OrderResponse(
                savedOrder.getOrderId(),
                savedOrder.getProductId(),
                savedOrder.getProductName(),
                savedOrder.getQuantity(),
                savedOrder.getStatus().name(),
                reservedBatchIds,
                "Order placed. Inventory reserved."
        );
    }
}
