package com.microservice.order_service.exception;

public class OrderLineItemsMissingException extends RuntimeException {
    public OrderLineItemsMissingException(String message) {
        super(message);
    }
}
