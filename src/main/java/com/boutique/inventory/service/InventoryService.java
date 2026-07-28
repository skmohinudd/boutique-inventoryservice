package com.boutique.inventory.service;

import com.boutique.inventory.client.ProductClient;
import com.boutique.inventory.client.ProductClientResponse;
import com.boutique.inventory.dto.CreateInventoryRequest;
import com.boutique.inventory.dto.InventoryResponse;
import com.boutique.inventory.entity.Inventory;
import com.boutique.inventory.repository.InventoryRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class InventoryService {

    private final InventoryRepository inventoryRepository;
    private final ProductClient productClient;

    public InventoryService(
            InventoryRepository inventoryRepository,
            ProductClient productClient
    ) {
        this.inventoryRepository = inventoryRepository;
        this.productClient = productClient;
    }

    @Transactional
    public InventoryResponse createInventory(CreateInventoryRequest request) {

        if (inventoryRepository.existsById(request.productId())) {
            throw new IllegalArgumentException(
                    "Inventory already exists for product " +
                            request.productId()
            );
        }

        ProductClientResponse product =
                productClient.getProduct(request.productId());

        if (!"ACTIVE".equalsIgnoreCase(product.status())) {
            throw new IllegalArgumentException(
                    "Inventory cannot be created for inactive product " +
                            request.productId()
            );
        }

        Inventory inventory = Inventory.builder()
                .productId(request.productId())
                .availableQuantity(request.availableQuantity())
                .reservedQuantity(0)
                .build();

        return toResponse(
                inventoryRepository.save(inventory)
        );
    }

    @Transactional(readOnly = true)
    public InventoryResponse getInventory(UUID productId) {

        Inventory inventory = inventoryRepository
                .findById(productId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Inventory not found for product " +
                                        productId
                        )
                );

        return toResponse(inventory);
    }

    private InventoryResponse toResponse(Inventory inventory) {

        int sellableQuantity =
                inventory.getAvailableQuantity()
                        - inventory.getReservedQuantity();

        return new InventoryResponse(
                inventory.getProductId(),
                inventory.getAvailableQuantity(),
                inventory.getReservedQuantity(),
                sellableQuantity,
                inventory.getVersion(),
                inventory.getCreatedAt(),
                inventory.getUpdatedAt()
        );
    }
}