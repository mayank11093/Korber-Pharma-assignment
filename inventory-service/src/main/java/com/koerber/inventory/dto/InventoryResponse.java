package com.koerber.inventory.dto;

import java.util.List;

public record InventoryResponse(Long productId, String productName, List<BatchDto> batches, String error) {
    public InventoryResponse(Long productId, String productName, List<BatchDto> batches) {
        this(productId, productName, batches, null);
    }

    public InventoryResponse(Long productId, String error) {
        this(productId, null, null, error);
    }
}
