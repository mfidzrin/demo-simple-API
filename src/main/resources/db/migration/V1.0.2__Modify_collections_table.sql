-- V1.0.2 Add new columns to the collections table

ALTER TABLE collections
    ADD exchange_amount DECIMAL(19, 4) NULL CHECK (exchange_amount >= 0),
        exchange_currency CHAR(3) NULL CHECK (exchange_currency LIKE '[A-Z][A-Z][A-Z]');