-- V5__user_roles.sql
-- Creates the join table for User <-> Role (ManyToMany)

CREATE TABLE user_roles (
    user_id UUID NOT NULL,
    role_id UUID NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (user_id, role_id),
    CONSTRAINT fk_user_roles_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT fk_user_roles_role FOREIGN KEY (role_id) REFERENCES roles(id) ON DELETE CASCADE
);

-- Index for querying roles by user
CREATE INDEX idx_user_roles_user_id ON user_roles(user_id);

-- Index for querying users by role
CREATE INDEX idx_user_roles_role_id ON user_roles(role_id);
