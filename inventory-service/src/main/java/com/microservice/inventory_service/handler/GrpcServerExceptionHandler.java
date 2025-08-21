package com.microservice.inventory_service.handler;

import com.microservice.inventory_service.exception.InsufficientInventoryException;
import com.microservice.inventory_service.exception.ProductOutOfStockException;
import com.microservice.inventory_service.exception.SkuNotFoundException;
import io.grpc.Status;
import io.grpc.stub.StreamObserver;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

@Component
@Slf4j
public class GrpcServerExceptionHandler {
    private final Map<Class<?>, ExceptionMapping> mappings = new HashMap<>();

    private record ExceptionMapping(Status status, String logMessage) {
        void handle(Exception e, StreamObserver<?> observer) {
            String description = e.getClass().getSimpleName() + ": " + e.getMessage();
            log.error("{}: {}", logMessage, e.getMessage());
            observer.onError(status.withDescription(description).asRuntimeException());
        }
    }

    public GrpcServerExceptionHandler() {
        mappings.put(SkuNotFoundException.class,
                new ExceptionMapping(Status.NOT_FOUND, "SKU not found"));
        mappings.put(InsufficientInventoryException.class,
                new ExceptionMapping(Status.INVALID_ARGUMENT, "Insufficient Inventory"));
        mappings.put(ProductOutOfStockException.class,
                new ExceptionMapping(Status.INVALID_ARGUMENT,"Product Out Of Stock"));
        mappings.put(Exception.class,
                new ExceptionMapping(Status.INTERNAL, "Error processing request"));
    }

    public <T> void handleException(Exception exception, StreamObserver<T> responseObserver) {
        ExceptionMapping mapping = mappings.getOrDefault(exception.getClass(),
                mappings.get(Exception.class));
        mapping.handle(exception, responseObserver);
    }
}