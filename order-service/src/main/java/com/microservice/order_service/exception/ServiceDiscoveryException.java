package com.microservice.order_service.exception;

public class ServiceDiscoveryException extends RuntimeException {
    public ServiceDiscoveryException(String message) {
        super(message);
    }
}
