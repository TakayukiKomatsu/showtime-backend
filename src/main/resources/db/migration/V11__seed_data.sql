-- V11__seed_data.sql
-- Seed data for development/testing

-- =====================
-- Studio: Netflix Demo
-- =====================
INSERT INTO studios (id, name, slug, active, owner_id, created_at, updated_at)
VALUES (
    '11111111-1111-1111-1111-111111111111',
    'Netflix Demo',
    'netflix',
    TRUE,
    NULL,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
);

-- =====================
-- Admin User
-- Email: admin@netflix.com
-- Password: password
-- =====================
INSERT INTO users (id, name, email, password, active, studio_id, created_at, updated_at)
VALUES (
    '22222222-2222-2222-2222-222222222222',
    'Admin User',
    'admin@netflix.com',
    '$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG',
    TRUE,
    '11111111-1111-1111-1111-111111111111',
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
);

-- Update studio owner
UPDATE studios SET owner_id = '22222222-2222-2222-2222-222222222222'
WHERE id = '11111111-1111-1111-1111-111111111111';

-- =====================
-- Regular User
-- Email: user@netflix.com
-- Password: password
-- =====================
INSERT INTO users (id, name, email, password, active, studio_id, created_at, updated_at)
VALUES (
    '33333333-3333-3333-3333-333333333333',
    'Regular User',
    'user@netflix.com',
    '$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG',
    TRUE,
    '11111111-1111-1111-1111-111111111111',
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
);

-- =====================
-- Roles
-- =====================
INSERT INTO roles (id, name, studio_id, created_at, updated_at)
VALUES (
    '44444444-4444-4444-4444-444444444444',
    'ADMIN',
    '11111111-1111-1111-1111-111111111111',
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
);

INSERT INTO roles (id, name, studio_id, created_at, updated_at)
VALUES (
    '55555555-5555-5555-5555-555555555555',
    'USER',
    '11111111-1111-1111-1111-111111111111',
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
);

-- =====================
-- User-Role Assignments
-- =====================
INSERT INTO user_roles (user_id, role_id)
VALUES ('22222222-2222-2222-2222-222222222222', '44444444-4444-4444-4444-444444444444');

INSERT INTO user_roles (user_id, role_id)
VALUES ('33333333-3333-3333-3333-333333333333', '55555555-5555-5555-5555-555555555555');

-- =====================
-- Role-Permission Assignments (Admin gets all permissions)
-- =====================
INSERT INTO role_permissions (role_id, permission_id)
SELECT '44444444-4444-4444-4444-444444444444', id FROM permissions;

-- Regular user gets basic permissions
INSERT INTO role_permissions (role_id, permission_id)
SELECT '55555555-5555-5555-5555-555555555555', id FROM permissions
WHERE name IN ('SHOW_READ', 'REVIEW_CREATE', 'REVIEW_READ', 'REVIEW_UPDATE', 'FAVORITE_CREATE', 'FAVORITE_READ', 'FAVORITE_DELETE');

-- =====================
-- Sample Shows
-- =====================
INSERT INTO shows (id, studio_id, title, description, type, release_year, average_score, total_reviews, created_at, updated_at)
VALUES
    ('aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa', '11111111-1111-1111-1111-111111111111', 'The Matrix', 'A computer hacker learns about the true nature of reality.', 'MOVIE', 1999, 4.5, 100, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

INSERT INTO shows (id, studio_id, title, description, type, release_year, average_score, total_reviews, created_at, updated_at)
VALUES
    ('bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbbbb', '11111111-1111-1111-1111-111111111111', 'Attack on Titan', 'Humanity fights for survival against giant humanoids.', 'ANIME', 2013, 4.8, 250, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

INSERT INTO shows (id, studio_id, title, description, type, release_year, average_score, total_reviews, created_at, updated_at)
VALUES
    ('cccccccc-cccc-cccc-cccc-cccccccccccc', '11111111-1111-1111-1111-111111111111', 'Breaking Bad', 'A chemistry teacher turns to cooking meth.', 'SERIES', 2008, 4.9, 500, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

INSERT INTO shows (id, studio_id, title, description, type, release_year, average_score, total_reviews, created_at, updated_at)
VALUES
    ('dddddddd-dddd-dddd-dddd-dddddddddddd', '11111111-1111-1111-1111-111111111111', 'Inception', 'A thief who enters dreams to steal secrets.', 'MOVIE', 2010, 4.7, 150, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

INSERT INTO shows (id, studio_id, title, description, type, release_year, average_score, total_reviews, created_at, updated_at)
VALUES
    ('eeeeeeee-eeee-eeee-eeee-eeeeeeeeeeee', '11111111-1111-1111-1111-111111111111', 'Death Note', 'A student discovers a notebook that kills anyone whose name is written in it.', 'ANIME', 2006, 4.6, 200, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

INSERT INTO shows (id, studio_id, title, description, type, release_year, average_score, total_reviews, created_at, updated_at)
VALUES
    ('ffffffff-ffff-ffff-ffff-ffffffffffff', '11111111-1111-1111-1111-111111111111', 'Stranger Things', 'A group of kids encounter supernatural forces in their small town.', 'SERIES', 2016, 4.4, 300, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);
