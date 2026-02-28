-- Flyway migration: add identifier (UUID) column to patients and populate existing rows

SET @cnt = (SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='patients' AND COLUMN_NAME='identifier');
SET @sql = IF(@cnt=0, 'ALTER TABLE patients ADD COLUMN identifier VARCHAR(36) DEFAULT NULL', 'SELECT 0');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- Populate existing rows with UUID() where identifier is NULL or empty string
-- (some code paths may have inserted empty string; convert those too)
UPDATE patients SET identifier = UUID() WHERE identifier IS NULL OR identifier = '';

-- Add unique index (if not exists) and make not null
SET @idx = (SELECT COUNT(*) FROM INFORMATION_SCHEMA.STATISTICS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='patients' AND INDEX_NAME='ux_patients_identifier');
SET @sql = IF(@idx=0, 'ALTER TABLE patients ADD UNIQUE INDEX ux_patients_identifier (identifier)', 'SELECT 0');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @sql = 'ALTER TABLE patients MODIFY identifier VARCHAR(36) NOT NULL'; PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;
