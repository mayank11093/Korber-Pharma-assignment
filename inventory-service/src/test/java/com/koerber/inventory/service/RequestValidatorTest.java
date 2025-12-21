package com.koerber.inventory.service;

import com.koerber.inventory.dto.InventoryUpdateRequest;
import com.koerber.inventory.exception.ErrorCode;
import com.koerber.inventory.exception.InventoryServiceException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class RequestValidatorTest {

    @Test
    void validateRequestWhenProductIdNull() {
        InventoryUpdateRequest request = new InventoryUpdateRequest(null, null);
        InventoryServiceException exception = assertThrows(InventoryServiceException.class,
                () -> RequestValidator.validateInventoryUpdateRequest(request));
        assertEquals(ErrorCode.INVALID_REQUEST, exception.getErrorCode());
        assertEquals("Invalid product ID", exception.getErrorMessage());
    }

    @Test
    void validateRequestWhenQuantityNull() {
        InventoryUpdateRequest request = new InventoryUpdateRequest(1001L, null);
        InventoryServiceException exception = assertThrows(InventoryServiceException.class,
                () -> RequestValidator.validateInventoryUpdateRequest(request));
        assertEquals(ErrorCode.INVALID_REQUEST, exception.getErrorCode());
        assertEquals("Quantity should be non-null positive", exception.getErrorMessage());
    }

    @Test
    void validateRequestWhenQuantityZeroOrNegative() {
        InventoryUpdateRequest request = new InventoryUpdateRequest(1001L, 0L);
        InventoryServiceException exception = assertThrows(InventoryServiceException.class,
                () -> RequestValidator.validateInventoryUpdateRequest(request));
        assertEquals(ErrorCode.INVALID_REQUEST, exception.getErrorCode());
        assertEquals("Quantity should be non-null positive", exception.getErrorMessage());

        InventoryUpdateRequest request1 = new InventoryUpdateRequest(1001L, -3L);
        InventoryServiceException exception1 = assertThrows(InventoryServiceException.class,
                () -> RequestValidator.validateInventoryUpdateRequest(request1));
        assertEquals(ErrorCode.INVALID_REQUEST, exception1.getErrorCode());
        assertEquals("Quantity should be non-null positive", exception1.getErrorMessage());
    }

    @Test
    void validateInventoryNoIssues() {
        InventoryUpdateRequest request = new InventoryUpdateRequest(1001L, 10L);
        assertDoesNotThrow(()-> RequestValidator.validateInventoryUpdateRequest(request));
    }
}

