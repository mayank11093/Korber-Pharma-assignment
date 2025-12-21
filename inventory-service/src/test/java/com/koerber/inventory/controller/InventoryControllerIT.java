package com.koerber.inventory.controller;

import com.koerber.inventory.dto.InventoryResponse;
import com.koerber.inventory.exception.ErrorCode;
import com.koerber.inventory.exception.InventoryServiceException;
import com.koerber.inventory.model.ProductInventory;
import com.koerber.inventory.service.InventoryService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(InventoryController.class)
class InventoryControllerIT {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private InventoryService service;

    @Test
    void getInventory() throws Exception {
        InventoryResponse resp = new InventoryResponse(1005L, "Smartwatch", List.of());
        when(service.getBatchesSorted(1005L)).thenReturn(resp);

        mockMvc.perform(get("/inventory/1005"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.productId").value(1005))
                .andExpect(jsonPath("$.productName").value("Smartwatch"));
    }

    @Test
    void getInventoryProductNotFound() throws Exception {
        long pid = 2000L;
        when(service.getBatchesSorted(pid)).thenThrow(new InventoryServiceException("Product with id 2000 not found.", ErrorCode.PRODUCT_NOT_FOUND));

        mockMvc.perform(get("/inventory/" + pid))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.productId").value(pid))
                .andExpect(jsonPath("$.error").value("Product with id 2000 not found."));
    }

    @Test
    void getInventoryThrows500Error() throws Exception {
        long pid = 3000L;
        when(service.getBatchesSorted(pid)).thenThrow(new RuntimeException("boom"));

        mockMvc.perform(get("/inventory/" + pid))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.productId").value(pid))
                .andExpect(jsonPath("$.error").value("Unexpected error"));
    }

    @Test
    void updateInventoryMissingQuantity() throws Exception {
        String payload = "{\"productId\":1002}";

        mockMvc.perform(post("/inventory/update")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.productId").value(1002))
                .andExpect(jsonPath("$.error").value("Quantity should be non-null positive"));
    }

    @Test
    void updateInventoryQuantityZero() throws Exception {
        String payload = "{\"productId\":1002, \"quantity\":0}";

        mockMvc.perform(post("/inventory/update")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.productId").value(1002))
                .andExpect(jsonPath("$.error").value("Quantity should be non-null positive"));
    }

    @Test
    void updateInventoryInsufficientStock() throws Exception {
        doThrow(new InventoryServiceException("Insufficient inventory", ErrorCode.INSUFFICIENT_STOCK))
                .when(service).reserveInventory(any());

        String payload = "{\"productId\":1002, \"quantity\":999}";

        mockMvc.perform(post("/inventory/update")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.productId").value(1002))
                .andExpect(jsonPath("$.error").value("Insufficient inventory"));
    }

    @Test
    void updateInventory() throws Exception {
        ProductInventory pi = mock(ProductInventory.class);
        when(pi.productName()).thenReturn("ProductA");
        when(pi.batchIds()).thenReturn(List.of(11L, 12L));
        when(service.reserveInventory(any())).thenReturn(pi);

        String payload = "{\"productId\":1002, \"quantity\":3}";

        mockMvc.perform(post("/inventory/update")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.productId").value(1002))
                .andExpect(jsonPath("$.reservedFromBatchIds").isArray())
                .andExpect(jsonPath("$.reservedFromBatchIds[0]").value(11))
                .andExpect(jsonPath("$.message").value("Inventory reserved"));
    }

    @Test
    void updateInventoryThrows500Error() throws Exception {
        doThrow(new RuntimeException("boom")).when(service).reserveInventory(any());

        String payload = "{\"productId\":1002, \"quantity\":1}";

        mockMvc.perform(post("/inventory/update")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.productId").value(1002))
                .andExpect(jsonPath("$.error").value("Unexpected error"));
    }
}
