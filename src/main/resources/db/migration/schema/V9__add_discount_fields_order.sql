ALTER TABLE orders
    ADD subtotal_amount DECIMAL(10, 2) NOT NULL DEFAULT 0.00,
    ADD subtotal_currency VARCHAR(3) NOT NULL DEFAULT 'USD';

ALTER TABLE orders
    ADD total_discount_amount DECIMAL(10, 2) NOT NULL DEFAULT 0.00,
    ADD total_discount_currency VARCHAR(3) NOT NULL DEFAULT 'USD';