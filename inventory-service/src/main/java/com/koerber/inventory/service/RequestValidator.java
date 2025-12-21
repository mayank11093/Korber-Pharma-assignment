package com.koerber.inventory.service;

import com.koerber.inventory.dto.InventoryUpdateRequest;
import com.koerber.inventory.exception.ErrorCode;
import com.koerber.inventory.exception.InventoryServiceException;

public class RequestValidator {
    public static void validateInventoryUpdateRequest(InventoryUpdateRequest request) {
        if (request.productId() == null) {
            throw new InventoryServiceException("Invalid product ID", ErrorCode.INVALID_REQUEST);
        }
        if (request.quantity() == null || request.quantity() <= 0) {
            throw new InventoryServiceException("Quantity should be non-null positive", ErrorCode.INVALID_REQUEST);
        }
    }
}
