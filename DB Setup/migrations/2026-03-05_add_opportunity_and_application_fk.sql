-- Migration: align APPLICATION with JPA mapping that includes opportunity_id
-- Safe to run multiple times on MySQL 8.x
USE ITP_DB;

CREATE TABLE IF NOT EXISTS OPPORTUNITY (
  opportunity_id INT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
  company_id INT UNSIGNED NOT NULL,
  title VARCHAR(100) NOT NULL,
  description TEXT NULL,
  stipend_range VARCHAR(50) NULL,
  location VARCHAR(100) NULL,
  is_ppo_eligible BOOLEAN DEFAULT FALSE,
  min_cgpa DECIMAL(4,2) NULL,
  min_readiness_score DECIMAL(5,2) NULL,
  required_skills TEXT NULL,
  deadline DATETIME NULL,
  status VARCHAR(20) DEFAULT 'OPEN',
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_opportunity_company
    FOREIGN KEY (company_id) REFERENCES COMPANY(company_id) ON DELETE CASCADE,
  CONSTRAINT chk_opportunity_min_cgpa
    CHECK (min_cgpa IS NULL OR min_cgpa BETWEEN 0.00 AND 10.00),
  CONSTRAINT chk_opportunity_min_readiness
    CHECK (min_readiness_score IS NULL OR min_readiness_score BETWEEN 0.00 AND 100.00),
  CONSTRAINT chk_opportunity_status
    CHECK (status IN ('OPEN', 'CLOSED', 'DRAFT')),
  INDEX idx_opportunity_company_status (company_id, status),
  INDEX idx_opportunity_deadline (deadline)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

SET @has_col := (
  SELECT COUNT(*)
  FROM information_schema.COLUMNS
  WHERE TABLE_SCHEMA = DATABASE()
    AND TABLE_NAME = 'APPLICATION'
    AND COLUMN_NAME = 'opportunity_id'
);
SET @sql_add_col := IF(
  @has_col = 0,
  'ALTER TABLE APPLICATION ADD COLUMN opportunity_id INT UNSIGNED NULL AFTER company_id',
  'SELECT 1'
);
PREPARE stmt_add_col FROM @sql_add_col;
EXECUTE stmt_add_col;
DEALLOCATE PREPARE stmt_add_col;

SET @has_idx := (
  SELECT COUNT(*)
  FROM information_schema.STATISTICS
  WHERE TABLE_SCHEMA = DATABASE()
    AND TABLE_NAME = 'APPLICATION'
    AND INDEX_NAME = 'idx_application_opportunity'
);
SET @sql_add_idx := IF(
  @has_idx = 0,
  'ALTER TABLE APPLICATION ADD INDEX idx_application_opportunity (opportunity_id)',
  'SELECT 1'
);
PREPARE stmt_add_idx FROM @sql_add_idx;
EXECUTE stmt_add_idx;
DEALLOCATE PREPARE stmt_add_idx;

SET @has_fk := (
  SELECT COUNT(*)
  FROM information_schema.REFERENTIAL_CONSTRAINTS
  WHERE CONSTRAINT_SCHEMA = DATABASE()
    AND TABLE_NAME = 'APPLICATION'
    AND CONSTRAINT_NAME = 'fk_application_opportunity'
);
SET @sql_add_fk := IF(
  @has_fk = 0,
  'ALTER TABLE APPLICATION ADD CONSTRAINT fk_application_opportunity FOREIGN KEY (opportunity_id) REFERENCES OPPORTUNITY(opportunity_id) ON DELETE SET NULL',
  'SELECT 1'
);
PREPARE stmt_add_fk FROM @sql_add_fk;
EXECUTE stmt_add_fk;
DEALLOCATE PREPARE stmt_add_fk;

INSERT INTO OPPORTUNITY (
  company_id,
  title,
  description,
  stipend_range,
  location,
  is_ppo_eligible,
  min_cgpa,
  min_readiness_score,
  required_skills,
  deadline,
  status
)
SELECT
  c.company_id,
  CONCAT('Sample Role - ', c.company_name),
  CONCAT('Seeded demo opportunity for ', c.company_name),
  '20k-35k',
  'Coimbatore',
  TRUE,
  c.min_cgpa_required,
  c.min_readiness_score,
  c.required_skills_csv,
  DATE_ADD(NOW(), INTERVAL 20 DAY),
  'OPEN'
FROM COMPANY c
WHERE NOT EXISTS (SELECT 1 FROM OPPORTUNITY);

UPDATE APPLICATION a
JOIN (
  SELECT MIN(opportunity_id) AS opportunity_id, company_id
  FROM OPPORTUNITY
  GROUP BY company_id
) o ON o.company_id = a.company_id
SET a.opportunity_id = o.opportunity_id
WHERE a.opportunity_id IS NULL;
