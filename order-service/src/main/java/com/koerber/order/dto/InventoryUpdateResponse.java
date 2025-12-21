package com.koerber.order.dto;

import java.util.List;

public record InventoryUpdateResponse(
        Long productId,
        String productName,
        List<Long> reservedFromBatchIds,
        String message,
        String error,
        String details
) {
    public InventoryUpdateResponse(Long productId, String productName, List<Long> reservedFromBatchIds, String message) {
        this(productId, productName, reservedFromBatchIds, message, null, null);
    }

    public InventoryUpdateResponse(Long productId, String error, String details) {
        this(productId, null, null, null, error, details);
    }
}
