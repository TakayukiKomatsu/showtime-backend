-- V4__create_permissions.sql
-- Creates the permissions table (global, not tenant-specific)

CREATE TABLE permissions (
    id UUID PRIMARY KEY,
    name VARCHAR(50) NOT NULL,
    description VARCHAR(255),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Permission name is globally unique
CREATE UNIQUE INDEX idx_permissions_name ON permissions(name);

-- Insert default permissions
INSERT INTO permissions (id, name, description) VALUES
    (gen_random_uuid(), 'USER_CREATE', 'Create users'),
    (gen_random_uuid(), 'USER_READ', 'Read users'),
    (gen_random_uuid(), 'USER_UPDATE', 'Update users'),
    (gen_random_uuid(), 'USER_DELETE', 'Delete users'),
    (gen_random_uuid(), 'ROLE_CREATE', 'Create roles'),
    (gen_random_uuid(), 'ROLE_READ', 'Read roles'),
    (gen_random_uuid(), 'ROLE_UPDATE', 'Update roles'),
    (gen_random_uuid(), 'ROLE_DELETE', 'Delete roles'),
    (gen_random_uuid(), 'ORG_ADMIN', 'Full organization administration'),
    (gen_random_uuid(), 'ORG_READ', 'Read organization details'),
    (gen_random_uuid(), 'ORG_UPDATE', 'Update organization details');
