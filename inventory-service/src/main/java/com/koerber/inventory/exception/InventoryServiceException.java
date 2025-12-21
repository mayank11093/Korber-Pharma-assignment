package com.koerber.inventory.exception;

public class InventoryServiceException extends RuntimeException {

    private final String errorMessage;
    private final ErrorCode errorCode;


    public InventoryServiceException(String errorMessage, ErrorCode errorCode) {
        super(errorMessage);
        this.errorMessage = errorMessage;
        this.errorCode = errorCode;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public ErrorCode getErrorCode() {
        return errorCode;
    }
}
