package com.boutique.inventory.dto;

import java.time.Instant;
import java.util.UUID;

public record InventoryResponse(
        UUID productId,
        Integer availableQuantity,
        Integer reservedQuantity,
        Integer sellableQuantity,
        Long version,
        Instant createdAt,
        Instant updatedAt
) {
}