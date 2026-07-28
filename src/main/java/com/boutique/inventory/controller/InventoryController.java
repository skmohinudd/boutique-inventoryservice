package com.boutique.inventory.controller;

import com.boutique.inventory.dto.CreateInventoryRequest;
import com.boutique.inventory.dto.InventoryResponse;
import com.boutique.inventory.service.InventoryService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/inventory")
public class InventoryController {

    private final InventoryService inventoryService;

    public InventoryController(InventoryService inventoryService) {
        this.inventoryService = inventoryService;
    }

    @PostMapping
    public ResponseEntity<InventoryResponse> createInventory(
            @Valid @RequestBody CreateInventoryRequest request
    ) {
        InventoryResponse response =
                inventoryService.createInventory(request);

        return ResponseEntity
                .created(URI.create(
                        "/api/v1/inventory/" + response.productId()
                ))
                .body(response);
    }

    @GetMapping("/{productId}")
    public ResponseEntity<InventoryResponse> getInventory(
            @PathVariable UUID productId
    ) {
        return ResponseEntity.ok(
                inventoryService.getInventory(productId)
        );
    }
}