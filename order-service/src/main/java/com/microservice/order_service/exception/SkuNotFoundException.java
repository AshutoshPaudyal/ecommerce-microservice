package com.microservice.order_service.exception;

public class SkuNotFoundException extends ApplicationException {

    public SkuNotFoundException(String message) {
        super(message);
    }
}
