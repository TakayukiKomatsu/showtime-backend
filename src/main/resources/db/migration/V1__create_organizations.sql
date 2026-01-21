-- V1__create_organizations.sql
-- Creates the organizations table (tenant)

CREATE TABLE organizations (
    id UUID PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    slug VARCHAR(100) NOT NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Unique constraints
CREATE UNIQUE INDEX idx_organizations_name ON organizations(name);
CREATE UNIQUE INDEX idx_organizations_slug ON organizations(slug);

-- Index on active status
CREATE INDEX idx_organizations_active ON organizations(active);
