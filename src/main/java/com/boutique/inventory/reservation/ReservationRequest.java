package com.boutique.inventory.reservation;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.util.UUID;
public record ReservationRequest(@NotNull UUID orderId, @NotNull UUID productId, @Positive int quantity) {}
