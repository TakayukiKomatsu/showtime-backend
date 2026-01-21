-- V6__role_permissions.sql
-- Creates the join table for Role <-> Permission (ManyToMany)

CREATE TABLE role_permissions (
    role_id UUID NOT NULL,
    permission_id UUID NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (role_id, permission_id),
    CONSTRAINT fk_role_permissions_role FOREIGN KEY (role_id) REFERENCES roles(id) ON DELETE CASCADE,
    CONSTRAINT fk_role_permissions_permission FOREIGN KEY (permission_id) REFERENCES permissions(id) ON DELETE CASCADE
);

-- Index for querying permissions by role
CREATE INDEX idx_role_permissions_role_id ON role_permissions(role_id);

-- Index for querying roles by permission
CREATE INDEX idx_role_permissions_permission_id ON role_permissions(permission_id);
