-- V12__fix_review_counts.sql
-- Fix incorrect total_reviews and average_score values (no actual reviews exist)

UPDATE shows SET total_reviews = 0, average_score = 0.00;
