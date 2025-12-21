package com.koerber.order.client;

import com.koerber.order.dto.InventoryUpdateResponse;
import com.koerber.order.exception.ErrorCode;
import com.koerber.order.exception.OrderServiceException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.client.RestTemplate;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class InventoryClientTest {

    @Mock
    RestTemplate restTemplate;

    InventoryClient inventoryClient;

    @BeforeEach
    void setUp() {
        inventoryClient = new InventoryClient(restTemplate);
        ReflectionTestUtils.setField(inventoryClient, "baseUrl", "http://test-inventory");
    }

    @Test
    void reserveSuccessfulCall() {
        ResponseEntity<InventoryUpdateResponse> responseEntity = ResponseEntity.ok(new InventoryUpdateResponse(null,null,null));
        when(restTemplate.postForEntity(anyString(), any(), eq(InventoryUpdateResponse.class)))
                .thenReturn(responseEntity);
        ResponseEntity<InventoryUpdateResponse> response = inventoryClient.reserve(1L, 2);
        assertEquals(responseEntity, response);
    }

    @Test
    void reserveThrowsException() {
        when(restTemplate.postForEntity(anyString(), any(), eq(InventoryUpdateResponse.class))).thenThrow(RuntimeException.class);
        OrderServiceException exception = assertThrows(OrderServiceException.class, () -> inventoryClient.reserve(1L, 2));
        assertEquals("Failed to connect to Inventory Service", exception.getMessage());
        assertEquals(ErrorCode.REQUEST_FAILED, exception.getErrorCode());
    }
}

