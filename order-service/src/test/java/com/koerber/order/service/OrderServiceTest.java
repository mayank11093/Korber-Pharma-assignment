package com.koerber.order.service;

import com.koerber.order.client.InventoryClient;
import com.koerber.order.dto.InventoryUpdateResponse;
import com.koerber.order.dto.PlaceOrderRequest;
import com.koerber.order.dto.PlaceOrderResponse;
import com.koerber.order.exception.ErrorCode;
import com.koerber.order.exception.OrderServiceException;
import com.koerber.order.repository.OrderRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock
    OrderRepository repository;
    @Mock
    InventoryClient inventoryClient;
    @InjectMocks
    OrderService orderService;

    @Test
    void placeOrder() {
        PlaceOrderRequest placeOrderRequest = new PlaceOrderRequest(1001L, 20);
        when(inventoryClient.reserve(placeOrderRequest.productId(), placeOrderRequest.quantity()))
                .thenReturn(ResponseEntity.ok(new InventoryUpdateResponse(1001L,
                        "Test Product", List.of(1L, 2L), null)));
        PlaceOrderResponse placeOrderResponse = orderService.placeOrder(placeOrderRequest);
        assertNotNull(placeOrderResponse);
        assertEquals(placeOrderRequest.productId(), placeOrderResponse.productId());
        assertEquals(placeOrderRequest.quantity(), placeOrderResponse.quantity());
        assertEquals("Test Product", placeOrderResponse.productName());
        assertEquals("Order placed. Inventory reserved.", placeOrderResponse.message());
        assertEquals(2, placeOrderResponse.reservedFromBatchIds().size());
        assertEquals(List.of(1L, 2L), placeOrderResponse.reservedFromBatchIds());
        verify(repository).save(any());
        verify(inventoryClient).reserve(placeOrderRequest.productId(), placeOrderRequest.quantity());
    }

    @Test
    void placeOrderNullResult() {
        PlaceOrderRequest placeOrderRequest = new PlaceOrderRequest(1001L, 20);
        when(inventoryClient.reserve(placeOrderRequest.productId(), placeOrderRequest.quantity()))
                .thenReturn(ResponseEntity.ok(null));
        OrderServiceException orderServiceException = assertThrows(OrderServiceException.class, () -> orderService.placeOrder(placeOrderRequest));
        assertEquals("Null Response from Inventory Service", orderServiceException.getMessage());
        assertEquals(ErrorCode.REQUEST_FAILED, orderServiceException.getErrorCode());
        verify(repository, never()).save(any());
        verify(inventoryClient).reserve(placeOrderRequest.productId(), placeOrderRequest.quantity());
    }

    @Test
    void placeOrderInsufficientInventory() {
        PlaceOrderRequest placeOrderRequest = new PlaceOrderRequest(1001L, 20);
        when(inventoryClient.reserve(placeOrderRequest.productId(), placeOrderRequest.quantity()))
                .thenReturn(ResponseEntity.status(409).body(new InventoryUpdateResponse(placeOrderRequest.productId(),
                        "Insufficient Inventory for product", "Not enough stock available")));
        OrderServiceException orderServiceException = assertThrows(OrderServiceException.class,
                () -> orderService.placeOrder(placeOrderRequest));
        assertEquals("Insufficient Inventory for product", orderServiceException.getMessage());
        assertEquals(ErrorCode.INSUFFICIENT_INVENTORY, orderServiceException.getErrorCode());
        assertEquals("Not enough stock available", orderServiceException.getDetails());
        verify(repository, never()).save(any());
        verify(inventoryClient).reserve(placeOrderRequest.productId(), placeOrderRequest.quantity());
    }

    @Test
    void placeOrderInsufficientInventoryBodyNull() {
        PlaceOrderRequest placeOrderRequest = new PlaceOrderRequest(1001L, 20);
        when(inventoryClient.reserve(placeOrderRequest.productId(), placeOrderRequest.quantity()))
                .thenReturn(ResponseEntity.status(409).body(null));
        OrderServiceException orderServiceException = assertThrows(OrderServiceException.class,
                () -> orderService.placeOrder(placeOrderRequest));
        assertEquals("Insufficient Inventory", orderServiceException.getMessage());
        assertEquals(ErrorCode.INSUFFICIENT_INVENTORY, orderServiceException.getErrorCode());
        assertNull(orderServiceException.getDetails());
        verify(repository, never()).save(any());
        verify(inventoryClient).reserve(placeOrderRequest.productId(), placeOrderRequest.quantity());
    }

    @Test
    void placeOrderProductNotFound() {
        PlaceOrderRequest placeOrderRequest = new PlaceOrderRequest(1001L, 20);
        when(inventoryClient.reserve(placeOrderRequest.productId(), placeOrderRequest.quantity()))
                .thenReturn(ResponseEntity.status(404).body(new InventoryUpdateResponse(placeOrderRequest.productId(),
                        "Product not found in inventory", "No such Product")));
        OrderServiceException orderServiceException = assertThrows(OrderServiceException.class,
                () -> orderService.placeOrder(placeOrderRequest));
        assertEquals("Product not found in inventory", orderServiceException.getMessage());
        assertEquals(ErrorCode.PRODUCT_NOT_FOUND, orderServiceException.getErrorCode());
        assertEquals("No such Product", orderServiceException.getDetails());
        verify(repository, never()).save(any());
        verify(inventoryClient).reserve(placeOrderRequest.productId(), placeOrderRequest.quantity());
    }

    @Test
    void placeOrderProductNotFoundBodyNull() {
        PlaceOrderRequest placeOrderRequest = new PlaceOrderRequest(1001L, 20);
        when(inventoryClient.reserve(placeOrderRequest.productId(), placeOrderRequest.quantity()))
                .thenReturn(ResponseEntity.status(404).body(null));
        OrderServiceException orderServiceException = assertThrows(OrderServiceException.class,
                () -> orderService.placeOrder(placeOrderRequest));
        assertEquals("Product not found", orderServiceException.getMessage());
        assertEquals(ErrorCode.PRODUCT_NOT_FOUND, orderServiceException.getErrorCode());
        assertNull(orderServiceException.getDetails());
        verify(repository, never()).save(any());
        verify(inventoryClient).reserve(placeOrderRequest.productId(), placeOrderRequest.quantity());
    }

    @Test
    void placeOrderBadRequest() {
        PlaceOrderRequest placeOrderRequest = new PlaceOrderRequest(1001L, 20);
        when(inventoryClient.reserve(placeOrderRequest.productId(), placeOrderRequest.quantity()))
                .thenReturn(ResponseEntity.status(400).body(new InventoryUpdateResponse(placeOrderRequest.productId(),
                        "Bad Request", "Validation Error")));
        OrderServiceException orderServiceException = assertThrows(OrderServiceException.class,
                () -> orderService.placeOrder(placeOrderRequest));
        assertEquals("Bad Request", orderServiceException.getMessage());
        assertEquals(ErrorCode.BAD_REQUEST, orderServiceException.getErrorCode());
        assertEquals("Validation Error", orderServiceException.getDetails());
        verify(repository, never()).save(any());
        verify(inventoryClient).reserve(placeOrderRequest.productId(), placeOrderRequest.quantity());
    }

    @Test
    void placeOrderBadRequestBodyNull() {
        PlaceOrderRequest placeOrderRequest = new PlaceOrderRequest(1001L, 20);
        when(inventoryClient.reserve(placeOrderRequest.productId(), placeOrderRequest.quantity()))
                .thenReturn(ResponseEntity.status(400).body(null));
        OrderServiceException orderServiceException = assertThrows(OrderServiceException.class,
                () -> orderService.placeOrder(placeOrderRequest));
        assertEquals("Bad Request to Inventory Service", orderServiceException.getMessage());
        assertEquals(ErrorCode.BAD_REQUEST, orderServiceException.getErrorCode());
        assertNull(orderServiceException.getDetails());
        verify(repository, never()).save(any());
        verify(inventoryClient).reserve(placeOrderRequest.productId(), placeOrderRequest.quantity());
    }
}