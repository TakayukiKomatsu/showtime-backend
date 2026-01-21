-- V10__add_studio_id_to_reviews_and_favorites.sql
-- Adds studio_id column to reviews and favorites tables for direct tenant filtering

-- =====================
-- STEP 1: Add studio_id to reviews
-- =====================

ALTER TABLE reviews ADD COLUMN studio_id UUID;

-- Populate studio_id from shows table
UPDATE reviews r SET studio_id = (SELECT s.studio_id FROM shows s WHERE s.id = r.show_id);

-- Make studio_id NOT NULL after population
ALTER TABLE reviews ALTER COLUMN studio_id SET NOT NULL;

-- Add foreign key constraint
ALTER TABLE reviews ADD CONSTRAINT fk_reviews_studio
    FOREIGN KEY (studio_id) REFERENCES studios(id) ON DELETE CASCADE;

-- Create index for studio lookups
CREATE INDEX idx_reviews_studio_id ON reviews(studio_id);

-- =====================
-- STEP 2: Add studio_id to favorites
-- =====================

ALTER TABLE favorites ADD COLUMN studio_id UUID;

-- Populate studio_id from shows table
UPDATE favorites f SET studio_id = (SELECT s.studio_id FROM shows s WHERE s.id = f.show_id);

-- Make studio_id NOT NULL after population
ALTER TABLE favorites ALTER COLUMN studio_id SET NOT NULL;

-- Add foreign key constraint
ALTER TABLE favorites ADD CONSTRAINT fk_favorites_studio
    FOREIGN KEY (studio_id) REFERENCES studios(id) ON DELETE CASCADE;

-- Create index for studio lookups
CREATE INDEX idx_favorites_studio_id ON favorites(studio_id);
