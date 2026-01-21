-- V13__add_media_files_to_shows.sql
-- Add media_files column to shows table for storing uploaded image paths

ALTER TABLE shows ADD COLUMN media_files TEXT;
-- Stores comma-separated list of file paths (e.g., "uploads/show-uuid/image1.png,uploads/show-uuid/image2.jpg")
