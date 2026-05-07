CREATE TABLE promotions
(
    id                  UUID                        NOT NULL,
    name                VARCHAR(255)                NOT NULL,
    type                VARCHAR(255)                NOT NULL,
    discount_percentage DECIMAL(5, 2)               NOT NULL,
    start_date          TIMESTAMP WITHOUT TIME ZONE NOT NULL,
    end_date            TIMESTAMP WITHOUT TIME ZONE NOT NULL,
    is_active           BOOLEAN                     NOT NULL,
    created_at          TIMESTAMP WITHOUT TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at          TIMESTAMP WITHOUT TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    catalog_id          UUID,
    CONSTRAINT pk_promotions PRIMARY KEY (id)
);

ALTER TABLE promotions
    ADD CONSTRAINT uc_promotions_name UNIQUE (name);

ALTER TABLE promotions
    ADD CONSTRAINT FK_PROMOTIONS_ON_CATALOG FOREIGN KEY (catalog_id) REFERENCES catalogs (id);