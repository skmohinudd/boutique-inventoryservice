package com.boutique.inventory.reservation;

import jakarta.persistence.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(
        name = "inventory_reservations",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_inventory_reservation_order_product",
                columnNames = {"order_id", "product_id"}
        )
)
public class InventoryReservation {

    @Id
    private UUID id;

    @Column(name = "order_id", nullable = false)
    private UUID orderId;

    @Column(name = "product_id", nullable = false)
    private UUID productId;

    @Column(nullable = false)
    private int quantity;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ReservationStatus status;

    @Column(name = "expires_at", nullable = false)
    private Instant expiresAt;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Version
    private long version;

    protected InventoryReservation() {
    }

    public InventoryReservation(
            UUID orderId,
            UUID productId,
            int quantity,
            Instant expiresAt
    ) {
        if (quantity <= 0) {
            throw new IllegalArgumentException(
                    "Reservation quantity must be positive."
            );
        }

        this.id = UUID.randomUUID();
        this.orderId = orderId;
        this.productId = productId;
        this.quantity = quantity;
        this.status = ReservationStatus.RESERVED;
        this.expiresAt = expiresAt;
        this.createdAt = Instant.now();
    }

    public void commit() {
        requireReserved();
        status = ReservationStatus.COMMITTED;
    }

    public void release() {
        if (status == ReservationStatus.RELEASED) {
            return;
        }

        if (status == ReservationStatus.COMMITTED) {
            throw new IllegalStateException(
                    "Committed reservation cannot be released."
            );
        }

        status = ReservationStatus.RELEASED;
    }

    public void expire() {
        requireReserved();
        status = ReservationStatus.EXPIRED;
    }

    private void requireReserved() {
        if (status != ReservationStatus.RESERVED) {
            throw new IllegalStateException(
                    "Reservation is not RESERVED."
            );
        }
    }

    public UUID getId() {
        return id;
    }

    public UUID getOrderId() {
        return orderId;
    }

    public UUID getProductId() {
        return productId;
    }

    public int getQuantity() {
        return quantity;
    }

    public ReservationStatus getStatus() {
        return status;
    }

    public Instant getExpiresAt() {
        return expiresAt;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public long getVersion() {
        return version;
    }
}
