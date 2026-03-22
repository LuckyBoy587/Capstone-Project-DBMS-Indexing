-- Adds compatibility column for required skills tags without changing ddl-auto.
-- Existing required_skills_csv data is preserved and copied when new column is empty.

ALTER TABLE PLACEMENT_DRIVE
  ADD COLUMN IF NOT EXISTS required_skills VARCHAR(500) NULL;

UPDATE PLACEMENT_DRIVE
SET required_skills = LEFT(required_skills_csv, 500)
WHERE (required_skills IS NULL OR TRIM(required_skills) = '')
  AND required_skills_csv IS NOT NULL
  AND TRIM(required_skills_csv) <> '';
