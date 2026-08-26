CREATE TABLE IF NOT EXISTS inventory_reservations (
    id UUID PRIMARY KEY,
    order_id UUID NOT NULL,
    product_id UUID NOT NULL,
    quantity INTEGER NOT NULL CHECK (quantity > 0),
    status VARCHAR(20) NOT NULL,
    expires_at TIMESTAMPTZ NOT NULL,
    created_at TIMESTAMPTZ NOT NULL,
    version BIGINT NOT NULL DEFAULT 0,

    CONSTRAINT uk_inventory_reservation_order_product
        UNIQUE (order_id, product_id)
);

CREATE INDEX IF NOT EXISTS
    idx_inventory_reservations_order_id
    ON inventory_reservations(order_id);

CREATE INDEX IF NOT EXISTS
    idx_inventory_reservations_product_status
    ON inventory_reservations(product_id, status);

CREATE INDEX IF NOT EXISTS
    idx_inventory_reservations_expiry
    ON inventory_reservations(expires_at)
    WHERE status = 'RESERVED';
