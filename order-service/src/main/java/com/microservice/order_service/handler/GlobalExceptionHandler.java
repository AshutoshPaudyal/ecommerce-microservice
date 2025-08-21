package com.microservice.order_service.handler;

import com.microservice.order_service.exception.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.support.DefaultMessageSourceResolvable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

@ControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    private static Map<String, Object> defaultExceptionBody(Exception exception) {
        log.error("Error: {}", exception.getMessage());
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("message", exception.getMessage());
        body.put("timestamp", Instant.now());
        return body;
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<?> handleValidationExceptions(MethodArgumentNotValidException exception) {
        Map<String, Object> body = new LinkedHashMap<>();

        // Extract the first validation error message
        String errorMessage = exception.getBindingResult().getAllErrors().stream()
                .findFirst()
                .map(DefaultMessageSourceResolvable::getDefaultMessage)
                .orElse("Validation error occurred");

        body.put("message", errorMessage);
        body.put("timestamp", Instant.now());

        return new ResponseEntity<>(body, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<?> handleGenericException(Exception exception) {
        Map<String, Object> body = defaultExceptionBody(exception);
        return new ResponseEntity<>(body, HttpStatus.INTERNAL_SERVER_ERROR);
    }


    @ExceptionHandler(OrderLineItemsMissingException.class)
    public ResponseEntity<?> orderLineItemsNullException(OrderLineItemsMissingException exception) {
        Map<String, Object> body = defaultExceptionBody(exception);
        return new ResponseEntity<>(body, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(ProductOutOfStockException.class)
    public ResponseEntity<?> productOutOfStockException(ProductOutOfStockException exception) {
        Map<String, Object> body = defaultExceptionBody(exception);
        return new ResponseEntity<>(body, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(SkuNotFoundException.class)
    public ResponseEntity<?> skuNotFoundException(SkuNotFoundException exception) {
        Map<String, Object> body = defaultExceptionBody(exception);
        return new ResponseEntity<>(body, HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(ServiceDiscoveryException.class)
    public ResponseEntity<?> serviceDiscoveryException(ServiceDiscoveryException exception) {
        Map<String, Object> body = defaultExceptionBody(exception);
        return new ResponseEntity<>(body, HttpStatus.SERVICE_UNAVAILABLE);
    }

    @ExceptionHandler(InventoryServiceException.class)
    public ResponseEntity<?> inventoryServiceException(InventoryServiceException exception) {
        Map<String, Object> body = defaultExceptionBody(exception);
        return new ResponseEntity<>(body, HttpStatus.INTERNAL_SERVER_ERROR);
    }

    @ExceptionHandler(InsufficientInventoryException.class)
    public ResponseEntity<?> insufficientInventoryException(InsufficientInventoryException exception) {
        Map<String, Object> body = defaultExceptionBody(exception);
        return new ResponseEntity<>(body, HttpStatus.BAD_REQUEST);
    }

}
