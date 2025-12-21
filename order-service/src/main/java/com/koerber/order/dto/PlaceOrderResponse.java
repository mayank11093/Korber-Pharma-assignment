package com.koerber.order.dto;

import java.util.List;

public record PlaceOrderResponse(
        Long orderId,
        Long productId,
        String productName,
        Integer quantity,
        String status,
        List<Long> reservedFromBatchIds,
        String message,
        String error,
        String details
) {

    public PlaceOrderResponse(Long orderId, Long productId, String productName, Integer quantity,
                              String status, List<Long> reservedFromBatchIds, String message) {
        this(orderId, productId, productName, quantity, status, reservedFromBatchIds, message, null, null);
    }

    public PlaceOrderResponse(Long productId, String error, String details) {
        this(null, productId, null, null, null, null, null, error, details);
    }
}
