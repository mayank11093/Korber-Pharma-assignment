package com.koerber.order.service;

import com.koerber.order.client.InventoryClient;
import com.koerber.order.dto.InventoryUpdateResponse;
import com.koerber.order.dto.PlaceOrderRequest;
import com.koerber.order.dto.PlaceOrderResponse;
import com.koerber.order.exception.ErrorCode;
import com.koerber.order.exception.OrderServiceException;
import com.koerber.order.model.Order;
import com.koerber.order.repository.OrderRepository;
import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class OrderService {
    private final OrderRepository repo;
    private final InventoryClient inventoryClient;
    private final AtomicLong idSeq = new AtomicLong(5000); // simple generator

    public OrderService(OrderRepository repo, InventoryClient inventoryClient) {
        this.repo = repo;
        this.inventoryClient = inventoryClient;
    }

    @Transactional
    public PlaceOrderResponse placeOrder(PlaceOrderRequest req) {

        try {
            ResponseEntity<InventoryUpdateResponse> inventoryUpdateResponse = inventoryClient.reserve(req.productId(), req.quantity());
            InventoryUpdateResponse result = inventoryUpdateResponse.getBody();
            if (HttpStatus.OK.equals(inventoryUpdateResponse.getStatusCode())) {
                if (result == null) {
                    throw new OrderServiceException("Null Response from Inventory Service", ErrorCode.REQUEST_FAILED);
                }
                List<Long> reservedBatchIds = result.reservedFromBatchIds();

                Order order = new Order(idSeq.incrementAndGet(), req.productId(),
                        result.productName(),
                        req.quantity(), "PLACED", LocalDate.now());
                repo.save(order);

                return new PlaceOrderResponse(order.getOrderId(), order.getProductId(), order.getProductName(), order.getQuantity(), order.getStatus(),
                        reservedBatchIds != null ? reservedBatchIds.stream().toList() : List.of(),
                        "Order placed. Inventory reserved.", null, null);
            } else if (HttpStatus.CONFLICT.equals(inventoryUpdateResponse.getStatusCode())) {
                throw new OrderServiceException(
                        result != null ? result.error() : "Insufficient Inventory",
                        ErrorCode.INSUFFICIENT_INVENTORY,
                        result != null ? result.details() : null);
            } else if (HttpStatus.NOT_FOUND.equals(inventoryUpdateResponse.getStatusCode())) {
                throw new OrderServiceException(
                        result != null ? result.error() : "Product not found",
                        ErrorCode.PRODUCT_NOT_FOUND,
                        result != null ? result.details() : null);
            } else if (HttpStatus.BAD_REQUEST.equals(inventoryUpdateResponse.getStatusCode())) {
                throw new OrderServiceException(
                        result != null ? result.error() : "Bad Request to Inventory Service",
                        ErrorCode.BAD_REQUEST,
                        result != null ? result.details() : null);
            } else {
                throw new OrderServiceException("Unexpected response from Inventory Service", ErrorCode.REQUEST_FAILED);
            }
        } catch (DataAccessException e) {
            throw new OrderServiceException("Error Persisting order", ErrorCode.ORDER_CREATION_FAILED, e);
        } catch (OrderServiceException e) {
            throw e;
        } catch (Exception e) {
            throw new OrderServiceException("Error Creating Order", ErrorCode.UNEXPECTED_ERROR);
        }

    }
}

