CREATE TABLE order_discounts
(
    id                  UUID           NOT NULL,
    discount_name       VARCHAR(255)   NOT NULL,
    type                VARCHAR(255)   NOT NULL,
    discount_percentage DECIMAL(5, 2),
    amount_saved        DECIMAL(10, 2) NOT NULL,
    order_id            UUID           NOT NULL,
    CONSTRAINT pk_order_discounts PRIMARY KEY (id)
);

ALTER TABLE order_discounts
    ADD CONSTRAINT FK_ORDER_DISCOUNTS_ON_ORDER FOREIGN KEY (order_id) REFERENCES orders (id);