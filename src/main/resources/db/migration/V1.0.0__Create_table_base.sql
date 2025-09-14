-- V1.0.0 Create base tables for Finance Collections API
-- This migration creates the collections table based on the OpenAPI specification

-- Create collections schema
IF NOT EXISTS (SELECT *
               FROM sys.schemas
               WHERE name = 'demo')
    BEGIN
        EXEC ('CREATE SCHEMA demo');
    END

CREATE TABLE demo.collections
(
    id                UNIQUEIDENTIFIER PRIMARY KEY                                                                   DEFAULT NEWID(),
    name              NVARCHAR(100)  NOT NULL,
    amount            DECIMAL(19, 4) NOT NULL CHECK (amount >= 0),
    currency          CHAR(3)        NOT NULL CHECK (currency LIKE '[A-Z][A-Z][A-Z]'),
    exchange_amount   DECIMAL(19, 4) NULL,
    exchange_currency CHAR(3)        NULL,
    status            NVARCHAR(20)   NOT NULL CHECK (status IN ('PENDING', 'IN_PROGRESS', 'COMPLETED', 'CANCELLED')) DEFAULT 'PENDING',
    created_at        DATETIME2      NOT NULL                                                                        DEFAULT GETUTCDATE(),
    updated_at        DATETIME2      NULL,

    -- Additional database columns for auditing and optimization
    version           BIGINT         NOT NULL                                                                        DEFAULT 1,
    created_by        NVARCHAR(100)  NULL,
    updated_by        NVARCHAR(100)  NULL,
    is_deleted        BIT            NOT NULL                                                                        DEFAULT 0,
    deleted_at        DATETIME2      NULL,
    deleted_by        NVARCHAR(100)  NULL
);

-- Create indexes for better query performance
CREATE NONCLUSTERED INDEX IX_collections_status ON demo.collections (status) WHERE is_deleted = 0;
CREATE NONCLUSTERED INDEX IX_collections_currency ON demo.collections (currency) WHERE is_deleted = 0;
CREATE NONCLUSTERED INDEX IX_collections_created_at ON demo.collections (created_at) WHERE is_deleted = 0;
CREATE NONCLUSTERED INDEX IX_collections_amount ON demo.collections (amount) WHERE is_deleted = 0;

-- Create a filtered index for non-deleted records
CREATE NONCLUSTERED INDEX IX_collections_active ON demo.collections (id) WHERE is_deleted = 0;