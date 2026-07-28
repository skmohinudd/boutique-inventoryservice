package com.boutique.inventory.client;

import java.util.UUID;

public record ProductClientResponse(
        UUID id,
        String sku,
        String name,
        String status
) {
}