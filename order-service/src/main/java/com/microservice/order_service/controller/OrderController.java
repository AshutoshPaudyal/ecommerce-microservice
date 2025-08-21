package com.microservice.order_service.controller;


import com.microservice.order_service.dto.OrderRequest;
import com.microservice.order_service.dto.ResponseMessage;
import com.microservice.order_service.exception.ApplicationException;
import com.microservice.order_service.service.OrderService;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import io.github.resilience4j.timelimiter.annotation.TimeLimiter;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/api/order")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @PostMapping
    @ResponseStatus(HttpStatus.OK)
    @CircuitBreaker(name = "inventory", fallbackMethod = "fallBackMethod")
    @TimeLimiter(name = "inventory")
    @Retry(name = "inventory")
    //CompletableFuture is used because for time limiter it should be async
    public CompletableFuture<ResponseMessage> placeOrder(@Valid @RequestBody OrderRequest orderRequest) {
        return CompletableFuture.supplyAsync(() -> orderService.placeOrder(orderRequest));
    }

    public CompletableFuture<ResponseMessage> fallBackMethod(OrderRequest orderRequest, RuntimeException runtimeException) {
        if (runtimeException instanceof ApplicationException) {
            return CompletableFuture.supplyAsync(() -> new ResponseMessage(runtimeException.getMessage()));
        }
        return CompletableFuture.supplyAsync(() -> new ResponseMessage("Oops! Something went wrong, please order after some time!"));
    }
}
