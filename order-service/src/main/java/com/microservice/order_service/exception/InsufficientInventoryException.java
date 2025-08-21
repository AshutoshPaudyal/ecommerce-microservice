package com.microservice.order_service.exception;

public class InsufficientInventoryException extends ApplicationException {
    public InsufficientInventoryException(String message) {
        super(message);
    }
}
