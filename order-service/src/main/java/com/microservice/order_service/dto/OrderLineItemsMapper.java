package com.microservice.order_service.dto;

import com.microservice.order_service.model.OrderLineItems;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface OrderLineItemsMapper {
    List<OrderLineItems> mapToOrderLineItems(List<OrderLineItemsDto> orderLineItemsDtos);
    OrderLineItems mapToOrderLineItems(OrderLineItemsDto orderLineItemsDtos);
}
