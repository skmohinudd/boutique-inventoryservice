package com.boutique.inventory.reservation;
import java.time.Instant;
import java.util.UUID;
public record ReservationResponse(UUID id, UUID orderId, UUID productId, int quantity,
                                  ReservationStatus status, Instant expiresAt) {}
