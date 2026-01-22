package com.example.demo.order.client;

import com.example.demo.inventory.dto.InventoryResponse;
import com.example.demo.inventory.dto.InventoryUpdateRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.List;

@Component
@RequiredArgsConstructor
public class InventoryClient {
    
    private final WebClient.Builder webClientBuilder;
    
    @Value("${inventory.service.url:http://localhost:8080}")
    private String inventoryServiceUrl;
    
    public InventoryResponse getInventory(Long productId) {
        WebClient webClient = webClientBuilder.baseUrl(inventoryServiceUrl).build();
        
        return webClient.get()
                .uri("/inventory/{productId}", productId)
                .retrieve()
                .bodyToMono(InventoryResponse.class)
                .block();
    }
    
    public void updateInventory(Long productId, Integer quantity, List<Long> batchIds) {
        WebClient webClient = webClientBuilder.baseUrl(inventoryServiceUrl).build();
        
        InventoryUpdateRequest request = new InventoryUpdateRequest(productId, quantity, batchIds);
        
        webClient.post()
                .uri("/inventory/update")
                .bodyValue(request)
                .retrieve()
                .bodyToMono(String.class)
                .block();
    }
}
