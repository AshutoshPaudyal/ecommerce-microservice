package com.microservice.inventory_service.service;

import java.util.Map;

public interface InventoryService {
    void checkAndUpdateInventory(Map<String,Integer> mapOfSkuCodeAndQuantity);
}
