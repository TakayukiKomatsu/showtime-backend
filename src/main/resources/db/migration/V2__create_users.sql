-- V2__create_users.sql
-- Creates the users table with organization relationship

DROP TABLE IF EXISTS users CASCADE;

CREATE TABLE users (
    id UUID PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(255) NOT NULL,
    password VARCHAR(255) NOT NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    organization_id UUID NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_users_organization FOREIGN KEY (organization_id) REFERENCES organizations(id) ON DELETE CASCADE
);

-- Email unique within organization (composite unique constraint)
CREATE UNIQUE INDEX idx_users_org_email ON users(organization_id, email);

-- Index on organization for tenant queries
CREATE INDEX idx_users_organization_id ON users(organization_id);

-- Index on active status
CREATE INDEX idx_users_active ON users(active);

-- Index on created_at for sorting
CREATE INDEX idx_users_created_at ON users(created_at);
