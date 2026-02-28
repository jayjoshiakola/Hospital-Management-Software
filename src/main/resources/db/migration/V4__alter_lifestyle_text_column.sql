-- Flyway migration: convert `lifestyleadvices.text` to MEDIUMTEXT for larger content
-- This is MySQL-specific; adjust if your DB differs.
ALTER TABLE lifestyleadvices
  MODIFY COLUMN `text` MEDIUMTEXT;
