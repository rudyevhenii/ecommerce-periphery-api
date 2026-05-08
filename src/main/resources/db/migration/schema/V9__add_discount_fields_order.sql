ALTER TABLE orders
    ADD subtotal DECIMAL(10, 2);

ALTER TABLE orders
    ADD total_discount DECIMAL(10, 2);

ALTER TABLE orders
    ALTER COLUMN subtotal SET NOT NULL;

ALTER TABLE orders
    ALTER COLUMN total_discount SET NOT NULL;