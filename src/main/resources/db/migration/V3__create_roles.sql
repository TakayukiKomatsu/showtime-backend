-- V3__create_roles.sql
-- Creates the roles table

CREATE TABLE roles (
    id UUID PRIMARY KEY,
    name VARCHAR(50) NOT NULL,
    organization_id UUID NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_roles_organization FOREIGN KEY (organization_id) REFERENCES organizations(id) ON DELETE CASCADE
);

-- Role name unique within organization
CREATE UNIQUE INDEX idx_roles_org_name ON roles(organization_id, name);

-- Index on organization for tenant queries
CREATE INDEX idx_roles_organization_id ON roles(organization_id);
