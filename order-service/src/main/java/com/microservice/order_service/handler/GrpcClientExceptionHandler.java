package com.microservice.order_service.handler;


import com.microservice.order_service.exception.InsufficientInventoryException;
import com.microservice.order_service.exception.ProductOutOfStockException;
import com.microservice.order_service.exception.SkuNotFoundException;
import io.grpc.StatusRuntimeException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

@Component
@Slf4j
public class GrpcClientExceptionHandler {
    private final Map<String, Function<String, RuntimeException>> exceptionMappings = new HashMap<>();
    private static final String SKU_NOT_FOUND = "SkuNotFoundException:";
    private static final String INSUFFICIENT_INVENTORY = "InsufficientInventoryException:";
    private static final String PRODUCT_OUT_OF_STOCK = "ProductOutOfStockException:";

    public GrpcClientExceptionHandler() {
        exceptionMappings.put(SKU_NOT_FOUND, SkuNotFoundException::new);
        exceptionMappings.put(INSUFFICIENT_INVENTORY, InsufficientInventoryException::new);
        exceptionMappings.put(PRODUCT_OUT_OF_STOCK, ProductOutOfStockException::new);
    }

    public RuntimeException handleException(StatusRuntimeException e) {
        String errorMessage = e.getStatus().getDescription();
        log.error("gRPC service error: {}", errorMessage);

        if (errorMessage == null) {
            return new RuntimeException("Unknown error: " + e.getStatus().getCode());
        }

        for (Map.Entry<String, Function<String, RuntimeException>> entry : exceptionMappings.entrySet()) {
            String prefix = entry.getKey();
            if (errorMessage.startsWith(prefix)) {
                String message = errorMessage.substring(prefix.length()).trim();
                return entry.getValue().apply(message);
            }
        }

        return new RuntimeException(errorMessage);
    }
}