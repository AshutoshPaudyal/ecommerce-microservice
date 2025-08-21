package com.microservice.order_service.serviceimpl;

import com.microservice.inventory_service.grpc.InventoryRequest;
import com.microservice.inventory_service.grpc.InventoryServiceGrpc;
import com.microservice.order_service.dto.OrderLineItemsDto;
import com.microservice.order_service.dto.OrderLineItemsMapper;
import com.microservice.order_service.dto.OrderRequest;
import com.microservice.order_service.dto.ResponseMessage;
import com.microservice.order_service.event.OrderPlacedEvent;
import com.microservice.order_service.exception.*;
import com.microservice.order_service.handler.GrpcClientExceptionHandler;
import com.microservice.order_service.model.Order;
import com.microservice.order_service.model.OrderLineItems;
import com.microservice.order_service.repository.OrderRepository;
import com.microservice.order_service.service.OrderService;
import io.grpc.StatusRuntimeException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
@RequiredArgsConstructor
@Slf4j
public class OrderServiceImpl implements OrderService {

    private final OrderLineItemsMapper orderLineItemsMapper;
    private final OrderRepository orderRepository;
    private final InventoryServiceGrpc.InventoryServiceBlockingStub inventoryServiceStub;
    private final GrpcClientExceptionHandler grpcClientExceptionHandler;
    private final KafkaTemplate<String,OrderPlacedEvent> kafkaTemplate;

    @Transactional
    @Override
    public ResponseMessage placeOrder(OrderRequest orderRequest) {

        var orderLineItemsDtos = validateAndGetOrderLineItemsDto(orderRequest);

        var orderLineItems = mapOrderLineItemDtosToOrderLineItems(orderLineItemsDtos);

        var order = buildOrder(orderLineItems);

        var mapOfSkuCodeAndQuantity = extractSkuCodesAndQuantity(orderLineItems);

        //call inventory service and place order if product is in stock
        callInventoryServiceAndCheckAndUpdateInventory(mapOfSkuCodeAndQuantity);

        orderRepository.save(order);

        kafkaTemplate.send("notificationTopic",new OrderPlacedEvent(order.getOrderNumber()));

        return new ResponseMessage("Order Placed Successfully");
    }

    private List<OrderLineItemsDto> validateAndGetOrderLineItemsDto(OrderRequest orderRequest) {

        return Optional.ofNullable(orderRequest.getOrderLineItemsDtos())
                .filter(items -> !items.isEmpty())
                .orElseThrow(() -> new OrderLineItemsMissingException("Order line items is missing"));
    }

    private List<OrderLineItems> mapOrderLineItemDtosToOrderLineItems(List<OrderLineItemsDto> orderLineItemsDtos) {
        return orderLineItemsDtos.stream()
                .filter(Objects::nonNull)
                .map(orderLineItemsMapper::mapToOrderLineItems)
                .toList();
    }

    private static Order buildOrder(List<OrderLineItems> orderLineItems) {
        return Order.builder()
                .orderNumber(UUID.randomUUID().toString())
                .orderLineItems(orderLineItems)
                .build();
    }

    private Map<String, Integer> extractSkuCodesAndQuantity(List<OrderLineItems> orderLineItems) {
        Map<String, Integer> mapOfSkuCodeAndQuantity = new HashMap<>();
        orderLineItems.forEach(
                orderLineItem -> mapOfSkuCodeAndQuantity.put(orderLineItem.getSkuCode(), orderLineItem.getQuantity())
        );
        return mapOfSkuCodeAndQuantity;
    }

    private void callInventoryServiceAndCheckAndUpdateInventory(Map<String, Integer> mapOfSkuCodeAndQuantity) {
        try {
            var inventoryRequest = InventoryRequest.newBuilder()
                    .putAllSkuCodeAndQuantity(mapOfSkuCodeAndQuantity)
                    .build();

           inventoryServiceStub.checkAndUpdateInventory(inventoryRequest);

        } catch (StatusRuntimeException e) {
            throw grpcClientExceptionHandler.handleException(e);
        }
    }


}
