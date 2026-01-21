-- V8__rename_organization_to_studio_and_add_shows.sql
-- Transforms the multi-tenant system from Organization to Studio
-- Adds Show, Review, and Favorite tables for the streaming platform

-- =====================
-- STEP 1: Drop constraints that reference organization
-- =====================

-- Drop foreign key constraints
ALTER TABLE users DROP CONSTRAINT IF EXISTS fk_users_organization;
ALTER TABLE roles DROP CONSTRAINT IF EXISTS fk_roles_organization;

-- =====================
-- STEP 2: Rename organizations table to studios
-- =====================

ALTER TABLE organizations RENAME TO studios;

-- Rename indexes
ALTER INDEX IF EXISTS idx_organizations_name RENAME TO idx_studios_name;
ALTER INDEX IF EXISTS idx_organizations_slug RENAME TO idx_studios_slug;
ALTER INDEX IF EXISTS idx_organizations_active RENAME TO idx_studios_active;

-- =====================
-- STEP 3: Rename organization_id columns to studio_id
-- =====================

-- Users table
ALTER TABLE users RENAME COLUMN organization_id TO studio_id;
ALTER INDEX IF EXISTS idx_users_organization_id RENAME TO idx_users_studio_id;
ALTER INDEX IF EXISTS idx_users_org_email RENAME TO idx_users_studio_email;

-- Roles table
ALTER TABLE roles RENAME COLUMN organization_id TO studio_id;
ALTER INDEX IF EXISTS idx_roles_organization_id RENAME TO idx_roles_studio_id;
ALTER INDEX IF EXISTS idx_roles_org_name RENAME TO idx_roles_studio_name;

-- =====================
-- STEP 4: Re-add foreign key constraints
-- =====================

ALTER TABLE users ADD CONSTRAINT fk_users_studio
    FOREIGN KEY (studio_id) REFERENCES studios(id) ON DELETE CASCADE;

ALTER TABLE roles ADD CONSTRAINT fk_roles_studio
    FOREIGN KEY (studio_id) REFERENCES studios(id) ON DELETE CASCADE;

-- =====================
-- STEP 5: Create shows table
-- =====================

CREATE TABLE shows (
    id UUID PRIMARY KEY,
    studio_id UUID NOT NULL,
    title VARCHAR(255) NOT NULL,
    description TEXT,
    type VARCHAR(20) NOT NULL,
    release_year INTEGER,
    average_score DECIMAL(3,2) DEFAULT 0.00,
    total_reviews INTEGER DEFAULT 0,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_shows_studio FOREIGN KEY (studio_id) REFERENCES studios(id) ON DELETE CASCADE,
    CONSTRAINT chk_shows_type CHECK (type IN ('MOVIE', 'ANIME', 'SERIES')),
    CONSTRAINT chk_shows_average_score CHECK (average_score >= 0 AND average_score <= 5)
);

-- Indexes for shows
CREATE INDEX idx_shows_studio_id ON shows(studio_id);
CREATE INDEX idx_shows_type ON shows(type);
CREATE INDEX idx_shows_release_year ON shows(release_year);
CREATE INDEX idx_shows_average_score ON shows(average_score);
CREATE INDEX idx_shows_created_at ON shows(created_at);

-- Title unique within studio
CREATE UNIQUE INDEX idx_shows_studio_title ON shows(studio_id, title);

-- =====================
-- STEP 6: Create reviews table
-- =====================

CREATE TABLE reviews (
    id UUID PRIMARY KEY,
    user_id UUID NOT NULL,
    show_id UUID NOT NULL,
    score INTEGER NOT NULL,
    comment TEXT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_reviews_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT fk_reviews_show FOREIGN KEY (show_id) REFERENCES shows(id) ON DELETE CASCADE,
    CONSTRAINT chk_reviews_score CHECK (score >= 1 AND score <= 5)
);

-- Indexes for reviews
CREATE INDEX idx_reviews_user_id ON reviews(user_id);
CREATE INDEX idx_reviews_show_id ON reviews(show_id);
CREATE INDEX idx_reviews_score ON reviews(score);
CREATE INDEX idx_reviews_created_at ON reviews(created_at);

-- One review per user per show
CREATE UNIQUE INDEX idx_reviews_user_show ON reviews(user_id, show_id);

-- =====================
-- STEP 7: Create favorites table
-- =====================

CREATE TABLE favorites (
    id UUID PRIMARY KEY,
    user_id UUID NOT NULL,
    show_id UUID NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_favorites_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT fk_favorites_show FOREIGN KEY (show_id) REFERENCES shows(id) ON DELETE CASCADE
);

-- Indexes for favorites
CREATE INDEX idx_favorites_user_id ON favorites(user_id);
CREATE INDEX idx_favorites_show_id ON favorites(show_id);

-- One favorite per user per show
CREATE UNIQUE INDEX idx_favorites_user_show ON favorites(user_id, show_id);

-- =====================
-- STEP 8: Update permissions for streaming platform
-- =====================

-- Rename ORG permissions to STUDIO permissions
UPDATE permissions SET name = 'STUDIO_ADMIN', description = 'Full studio administration' WHERE name = 'ORG_ADMIN';
UPDATE permissions SET name = 'STUDIO_READ', description = 'Read studio details' WHERE name = 'ORG_READ';
UPDATE permissions SET name = 'STUDIO_UPDATE', description = 'Update studio details' WHERE name = 'ORG_UPDATE';

-- Add new permissions for shows, reviews, favorites
INSERT INTO permissions (id, name, description) VALUES
    (gen_random_uuid(), 'SHOW_CREATE', 'Create shows'),
    (gen_random_uuid(), 'SHOW_READ', 'Read shows'),
    (gen_random_uuid(), 'SHOW_UPDATE', 'Update shows'),
    (gen_random_uuid(), 'SHOW_DELETE', 'Delete shows'),
    (gen_random_uuid(), 'REVIEW_CREATE', 'Create reviews'),
    (gen_random_uuid(), 'REVIEW_READ', 'Read reviews'),
    (gen_random_uuid(), 'REVIEW_UPDATE', 'Update own reviews'),
    (gen_random_uuid(), 'REVIEW_DELETE', 'Delete reviews'),
    (gen_random_uuid(), 'FAVORITE_CREATE', 'Create favorites'),
    (gen_random_uuid(), 'FAVORITE_READ', 'Read favorites'),
    (gen_random_uuid(), 'FAVORITE_DELETE', 'Delete favorites');
