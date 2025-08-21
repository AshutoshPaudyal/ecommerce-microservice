package com.microservice.inventory_service.serviceimpl;

import com.google.protobuf.Empty;
import com.microservice.inventory_service.grpc.InventoryRequest;
import com.microservice.inventory_service.grpc.InventoryServiceGrpc;
import com.microservice.inventory_service.handler.GrpcServerExceptionHandler;
import com.microservice.inventory_service.service.InventoryService;
import io.grpc.stub.StreamObserver;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import net.devh.boot.grpc.server.service.GrpcService;

import java.util.Map;

@GrpcService
@RequiredArgsConstructor
@Slf4j
public class InventoryGrpcServiceImpl extends InventoryServiceGrpc.InventoryServiceImplBase {

    private final InventoryService inventoryService;
    private final GrpcServerExceptionHandler exceptionHandler;

    @Override
//    @SneakyThrows
    public void checkAndUpdateInventory(InventoryRequest request, StreamObserver<Empty> responseObserver) {
//        log.info("Wait Started");
//        Thread.sleep(10000);
//        log.info("Wait Ended");
        try {
            Map<String, Integer> skuCodeAndQuantityMap = request.getSkuCodeAndQuantityMap();

            inventoryService.checkAndUpdateInventory(skuCodeAndQuantityMap);

            responseObserver.onNext(Empty.getDefaultInstance());
            responseObserver.onCompleted();

        } catch (Exception e) {
            exceptionHandler.handleException(e, responseObserver);
        }
    }
}
