package com.microservice.order_service.service;

import com.microservice.order_service.dto.OrderRequest;
import com.microservice.order_service.dto.ResponseMessage;

public interface OrderService {

    ResponseMessage placeOrder(OrderRequest orderRequest);
}
