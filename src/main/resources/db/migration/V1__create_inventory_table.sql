CREATE TABLE inventory (
    product_id UUID PRIMARY KEY,
    available_quantity INTEGER NOT NULL,
    reserved_quantity INTEGER NOT NULL DEFAULT 0,
    version BIGINT NOT NULL DEFAULT 0,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL,

    CONSTRAINT chk_inventory_available_non_negative
        CHECK (available_quantity >= 0),

    CONSTRAINT chk_inventory_reserved_non_negative
        CHECK (reserved_quantity >= 0),

    CONSTRAINT chk_inventory_reserved_not_above_available
        CHECK (reserved_quantity <= available_quantity)
);