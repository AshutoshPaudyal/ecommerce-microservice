package com.microservice.inventory_service.serviceimpl;

import com.microservice.inventory_service.exception.InsufficientInventoryException;
import com.microservice.inventory_service.exception.ProductOutOfStockException;
import com.microservice.inventory_service.exception.SkuNotFoundException;
import com.microservice.inventory_service.model.Inventory;
import com.microservice.inventory_service.repository.InventoryRepository;
import com.microservice.inventory_service.service.InventoryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
@RequiredArgsConstructor
@Slf4j
public class InventoryServiceImpl implements InventoryService {

    private final InventoryRepository inventoryRepository;

    @Transactional
    @Override
    public void checkAndUpdateInventory(Map<String, Integer> mapOfSkuCodeAndQuantity) throws SkuNotFoundException {

        var setOfSkuCodes = mapOfSkuCodeAndQuantity.keySet();

        List<Inventory> inventories = inventoryRepository.findBySkuCodeIn(new ArrayList<>(setOfSkuCodes));

        validateSkuCodesExistInInventory(setOfSkuCodes, inventories);

        inventories.forEach(
                inventory -> updateInventoryItemQuantity(inventory, mapOfSkuCodeAndQuantity));

        inventoryRepository.saveAll(inventories);
    }

    private void updateInventoryItemQuantity(Inventory inventory, Map<String, Integer> mapOfSkuCodeAndQuantity) {
        var quantity = mapOfSkuCodeAndQuantity.get(inventory.getSkuCode());
        validateProductStock(inventory);
        var remainingQuantity = inventory.getQuantity() - quantity;
        if (remainingQuantity >= 0) {
            inventory.setQuantity(remainingQuantity);
        } else {
            throw new InsufficientInventoryException(
                    inventory.getSkuCode() +
                            ": " + quantity + " requested but " + inventory.getQuantity() + " available"
            );
        }
    }
    private void validateProductStock(Inventory inventory) {
        if (inventory.getQuantity() == 0) {
            throw new ProductOutOfStockException(inventory.getSkuCode() + " is not in stock");
        }
    }

    private void validateSkuCodesExistInInventory(Set<String> skuCodes, List<Inventory> inventories) {
        var missingSkuCodes = skuCodes.stream()
                .filter(skuCode -> inventories.stream()
                        .map(Inventory::getSkuCode)
                        .noneMatch(inventorySku -> inventorySku.equals(skuCode))
                )
                .toList();

        if (!missingSkuCodes.isEmpty()) {
            throw new SkuNotFoundException(String.join(", ", missingSkuCodes) + " are missing from inventory"
            );
        }
    }
}
