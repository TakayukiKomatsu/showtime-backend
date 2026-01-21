-- V9__add_owner_to_studios.sql
-- Adds owner_id column to studios table to track the admin user who owns the studio

ALTER TABLE studios ADD COLUMN owner_id UUID;

-- Add foreign key constraint
ALTER TABLE studios ADD CONSTRAINT fk_studios_owner
    FOREIGN KEY (owner_id) REFERENCES users(id) ON DELETE SET NULL;

-- Create index for owner lookups
CREATE INDEX idx_studios_owner_id ON studios(owner_id);
