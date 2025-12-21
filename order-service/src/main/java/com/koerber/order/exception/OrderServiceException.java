package com.koerber.order.exception;

public class OrderServiceException extends RuntimeException {

    private final String errorMessage;
    private final ErrorCode errorCode;
    private final String details;
    private final Throwable cause;


    public OrderServiceException(String errorMessage, ErrorCode errorCode) {
        super(errorMessage);
        this.errorMessage = errorMessage;
        this.errorCode = errorCode;
        this.cause = null;
        this.details = null;
    }
    public OrderServiceException(String errorMessage, ErrorCode errorCode, Throwable cause) {
        super(errorMessage);
        this.errorMessage = errorMessage;
        this.errorCode = errorCode;
        this.cause = cause;
        this.details = null;
    }
    public OrderServiceException(String errorMessage, ErrorCode errorCode, String details) {
        super(errorMessage);
        this.errorMessage = errorMessage;
        this.errorCode = errorCode;
        this.cause = null;
        this.details = details;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public ErrorCode getErrorCode() {
        return errorCode;
    }

    public String getDetails() {
        return details;
    }

    @Override
    public Throwable getCause() {
        return cause;
    }
}
