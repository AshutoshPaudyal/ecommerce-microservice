package com.microservice.order_service.mapper;

import com.microservice.order_service.dto.OrderRequest;
import com.microservice.order_service.model.Order;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface OrderMapper {

    Order requestToOrder(OrderRequest orderRequest);
}
