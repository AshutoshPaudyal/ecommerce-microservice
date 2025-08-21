package com.microservice.order_service.exception;

public class ProductOutOfStockException extends ApplicationException {

    public ProductOutOfStockException(String message) {
        super(message);
    }
}
