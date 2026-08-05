package com.boutique.inventory.reservation;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface InventoryReservationRepository
        extends JpaRepository<InventoryReservation, UUID> {

    List<InventoryReservation> findByOrderId(UUID orderId);

    Optional<InventoryReservation>
    findByOrderIdAndProductId(
            UUID orderId,
            UUID productId
    );

    boolean existsByOrderIdAndProductIdAndStatus(
            UUID orderId,
            UUID productId,
            ReservationStatus status
    );
}
