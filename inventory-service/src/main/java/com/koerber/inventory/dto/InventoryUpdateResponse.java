package com.koerber.inventory.dto;

import java.util.List;

public record InventoryUpdateResponse(
        Long productId,
        String productName,
        List<Long> reservedFromBatchIds,
        String message,
        String error
) {
    public InventoryUpdateResponse(Long productId,
                                   String productName,
                                   List<Long> reservedFromBatchIds,
                                   String message) {
        this(productId, productName, reservedFromBatchIds, message, null);
    }

    public InventoryUpdateResponse(Long productId,String error) {
        this(productId, null, null, null, error);
    }
}
