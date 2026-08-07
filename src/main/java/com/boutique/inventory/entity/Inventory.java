package com.boutique.inventory.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "inventory")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Inventory {
    @Id private UUID productId;
    @Column(nullable=false) private Integer availableQuantity;
    @Column(nullable=false) private Integer reservedQuantity;
    @Version private Long version;
    @Column(nullable=false, updatable=false) private Instant createdAt;
    @Column(nullable=false) private Instant updatedAt;

    @PrePersist void prePersist() {
        Instant now=Instant.now(); createdAt=now; updatedAt=now;
        if (reservedQuantity==null) reservedQuantity=0;
    }
    @PreUpdate void preUpdate(){ updatedAt=Instant.now(); }

    public void reserve(int quantity) {
        if (quantity <= 0) throw new IllegalArgumentException("Reservation quantity must be positive");
        int sellable = availableQuantity - reservedQuantity;
        if (quantity > sellable) throw new IllegalStateException("Insufficient sellable inventory");
        reservedQuantity += quantity;
    }
    public void commit(int quantity) {
        if (quantity > reservedQuantity) throw new IllegalStateException("Reserved inventory is insufficient");
        reservedQuantity -= quantity;
        availableQuantity -= quantity;
    }
    public void release(int quantity) {
        if (quantity > reservedQuantity) throw new IllegalStateException("Reserved inventory is insufficient");
        reservedQuantity -= quantity;
    }
    public void restoreCommitted(int quantity) {
        if (quantity <= 0) throw new IllegalArgumentException("Restore quantity must be positive");
        availableQuantity += quantity;
    }
}
