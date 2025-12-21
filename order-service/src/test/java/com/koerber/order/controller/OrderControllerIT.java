package com.koerber.order.controller;

import com.koerber.order.dto.PlaceOrderResponse;
import com.koerber.order.exception.ErrorCode;
import com.koerber.order.exception.OrderServiceException;
import com.koerber.order.service.OrderService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(OrderController.class)
class OrderControllerIT {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private OrderService service;

    @Test
    void placeOrderSuccess() throws Exception {
        PlaceOrderResponse response = new PlaceOrderResponse(1L, 1002L, "Laptop", 3,
                "PLACED", List.of(1L, 2L), "Order placed successfully");
        when(service.placeOrder(any())).thenReturn(response);

        String json = """
                { "productId": 1002, "quantity": 3 }
                """;

        mockMvc.perform(post("/order")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.orderId").value(1))
                .andExpect(jsonPath("$.productId").value(1002))
                .andExpect(jsonPath("$.productName").value("Laptop"))
                .andExpect(jsonPath("$.quantity").value(3))
                .andExpect(jsonPath("$.status").value("PLACED"))
                .andExpect(jsonPath("$.reservedFromBatchIds[0]").value(1))
                .andExpect(jsonPath("$.reservedFromBatchIds[1]").value(2))
                .andExpect(jsonPath("$.message").value("Order placed successfully"));
    }

    @Test
    void placeOrderQuantityMissing() throws Exception {
        String json = """
                { "productId": 1002 }
                """;

        mockMvc.perform(post("/order")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest())
                .andExpect(content().string(containsString("Quantity must be positive")));
    }

    @Test
    void placeOrderQuantityZero() throws Exception {
        String json = """
                { "productId": 1002, "quantity": 0 }
                """;

        mockMvc.perform(post("/order")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Quantity must be positive"));
    }

    @Test
    void placeOrderInsufficientInventory() throws Exception {
        doThrow(new OrderServiceException("out-of-stock", ErrorCode.INSUFFICIENT_INVENTORY)).when(service).placeOrder(any());

        String json = """
                { "productId": 1002, "quantity": 5 }
                """;

        mockMvc.perform(post("/order")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.productId").value(1002))
                .andExpect(jsonPath("$.error").value("out-of-stock"));
    }

    @Test
    void placeOrder_serviceThrowsGeneric_returns500() throws Exception {
        doThrow(new RuntimeException("boom")).when(service).placeOrder(any());

        String json = """
                { "productId": 1002, "quantity": 1 }
                """;

        mockMvc.perform(post("/order")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.productId").value(1002))
                .andExpect(jsonPath("$.error").value("Unexpected error"))
                .andExpect(jsonPath("$.details").value("boom"));
    }
}

