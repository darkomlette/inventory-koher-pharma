package com.example.demo.inventory.controller;

import com.example.demo.inventory.dto.InventoryUpdateRequest;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Arrays;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class InventoryControllerIntegrationTest {
    
    @Autowired
    private MockMvc mockMvc;
    
    @Autowired
    private ObjectMapper objectMapper;
    
    @Test
    void testGetInventory_Success() throws Exception {
        mockMvc.perform(get("/inventory/1001"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.productId").value(1001))
                .andExpect(jsonPath("$.productName").value("Laptop"))
                .andExpect(jsonPath("$.batches").isArray())
                .andExpect(jsonPath("$.batches[0].batchId").value(1))
                .andExpect(jsonPath("$.batches[0].quantity").exists());
    }
    
    @Test
    void testGetInventory_ProductNotFound() throws Exception {
        mockMvc.perform(get("/inventory/9999"))
                .andExpect(status().is5xxServerError());
    }
    
    @Test
    void testGetInventory_SortedByExpiryDate() throws Exception {
        mockMvc.perform(get("/inventory/1005"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.productId").value(1005))
                .andExpect(jsonPath("$.productName").value("Smartwatch"))
                .andExpect(jsonPath("$.batches").isArray())
                .andExpect(jsonPath("$.batches[0].expiryDate").value("2026-03-31"))
                .andExpect(jsonPath("$.batches[1].expiryDate").value("2026-04-24"))
                .andExpect(jsonPath("$.batches[2].expiryDate").value("2026-05-30"));
    }
    
    @Test
    void testUpdateInventory_Success() throws Exception {
        InventoryUpdateRequest request = new InventoryUpdateRequest(1001L, 5, Arrays.asList(1L));
        
        mockMvc.perform(post("/inventory/update")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(content().string("Inventory updated successfully"));
    }
}
