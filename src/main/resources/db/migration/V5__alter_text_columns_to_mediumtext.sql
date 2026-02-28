-- Flyway migration: alter all `text` columns to MEDIUMTEXT to match JPA mappings
-- MySQL syntax. Review and edit before applying to production. Backup DB first.

ALTER TABLE initialvitals MODIFY COLUMN `text` MEDIUMTEXT;
ALTER TABLE diagnosisentitys MODIFY COLUMN `text` MEDIUMTEXT;
ALTER TABLE typeofdischarges MODIFY COLUMN `text` MEDIUMTEXT;
ALTER TABLE treatmentplans MODIFY COLUMN `text` MEDIUMTEXT;
ALTER TABLE treatment_given MODIFY COLUMN `text` MEDIUMTEXT;
ALTER TABLE conditionatdischarges MODIFY COLUMN `text` MEDIUMTEXT;
ALTER TABLE treatmentatdischarges MODIFY COLUMN `text` MEDIUMTEXT;
ALTER TABLE operation_notes MODIFY COLUMN `text` MEDIUMTEXT;
ALTER TABLE surgicalhistoryevents MODIFY COLUMN `text` MEDIUMTEXT;
ALTER TABLE dateofdischarges MODIFY COLUMN `text` MEDIUMTEXT;
ALTER TABLE chiefcomplaints MODIFY COLUMN `text` MEDIUMTEXT;
ALTER TABLE currentmedications MODIFY COLUMN `text` MEDIUMTEXT;
ALTER TABLE insuranceproviders MODIFY COLUMN `text` MEDIUMTEXT;
ALTER TABLE followupinstructions MODIFY COLUMN `text` MEDIUMTEXT;
ALTER TABLE physicalexaminationfindings MODIFY COLUMN `text` MEDIUMTEXT;
ALTER TABLE prescribedmedications MODIFY COLUMN `text` MEDIUMTEXT;
ALTER TABLE presentingsymptoms MODIFY COLUMN `text` MEDIUMTEXT;
ALTER TABLE familyhistoryevents MODIFY COLUMN `text` MEDIUMTEXT;
ALTER TABLE diagnosisonadmissions MODIFY COLUMN `text` MEDIUMTEXT;
ALTER TABLE medicalhistoryevents MODIFY COLUMN `text` MEDIUMTEXT;
ALTER TABLE conditionatadmissions MODIFY COLUMN `text` MEDIUMTEXT;
ALTER TABLE lifestyleadvices MODIFY COLUMN `text` MEDIUMTEXT;

-- Note: If any table/column doesn't exist or is already MEDIUMTEXT, Flyway will fail the migration.
-- Consider splitting into per-table migrations or wrapping in conditional checks if your MySQL version supports them.
