-- Migration script for Placement Cell Module
-- Date: 2026-03-07
-- Fixed version to handle index dependencies

USE ITP_DB;

-- 1. Drop existing Opportunity table and associated Application FK
-- We drop the foreign key first
ALTER TABLE APPLICATION DROP FOREIGN KEY fk_application_opportunity;

-- We need to ensure student_id has its own index because fk_application_student 
-- might be using uq_application_student_opportunity as its underlying index.
ALTER TABLE APPLICATION ADD INDEX idx_application_student_temp (student_id);

-- Now we can drop the other indices
ALTER TABLE APPLICATION DROP INDEX idx_application_opportunity_status;
ALTER TABLE APPLICATION DROP INDEX idx_application_opportunity;
ALTER TABLE APPLICATION DROP INDEX uq_application_student_opportunity;

DROP TABLE IF EXISTS OPPORTUNITY;

-- 2. Create PLACEMENT_DRIVE table
CREATE TABLE PLACEMENT_DRIVE (
  drive_id INT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
  company_id INT UNSIGNED NOT NULL,
  created_by_user_id INT UNSIGNED NULL,
  title VARCHAR(150) NOT NULL,
  job_role VARCHAR(100) NULL,
  description TEXT NULL,
  location VARCHAR(100) NULL,
  job_type ENUM('INTERNSHIP', 'FULL_TIME', 'BOTH') DEFAULT 'INTERNSHIP',
  stipend_range VARCHAR(50) NULL,
  min_cgpa DECIMAL(4,2) NULL,
  min_readiness_score DECIMAL(5,2) NULL,
  graduation_year YEAR NULL,
  allowed_departments_csv TEXT NULL,
  required_skills_csv TEXT NULL,
  application_deadline DATETIME NULL,
  drive_date DATETIME NULL,
  status ENUM('DRAFT', 'PUBLISHED', 'IN_PROGRESS', 'COMPLETED', 'CLOSED', 'CANCELLED') DEFAULT 'DRAFT',
  is_published BOOLEAN DEFAULT FALSE,
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  CONSTRAINT fk_drive_company FOREIGN KEY (company_id) REFERENCES COMPANY(company_id) ON DELETE CASCADE,
  CONSTRAINT fk_drive_created_by FOREIGN KEY (created_by_user_id) REFERENCES PLACEMENT_CELL_USER(placement_user_id) ON DELETE SET NULL,
  INDEX idx_drive_company (company_id),
  INDEX idx_drive_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 3. Create DRIVE_ROUND table
CREATE TABLE DRIVE_ROUND (
  round_id INT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
  drive_id INT UNSIGNED NOT NULL,
  round_name VARCHAR(100) NOT NULL,
  round_type ENUM('APTITUDE', 'CODING', 'TECHNICAL_INTERVIEW', 'HR_INTERVIEW', 'GROUP_DISCUSSION', 'OTHER') NOT NULL,
  round_order INT DEFAULT 0,
  scheduled_at DATETIME NULL,
  venue_or_link VARCHAR(255) NULL,
  instructions TEXT NULL,
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  CONSTRAINT fk_round_drive FOREIGN KEY (drive_id) REFERENCES PLACEMENT_DRIVE(drive_id) ON DELETE CASCADE,
  INDEX idx_round_drive (drive_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 4. Update APPLICATION table
-- First, rename opportunity_id to drive_id
ALTER TABLE APPLICATION CHANGE COLUMN opportunity_id drive_id INT UNSIGNED NULL;

-- Re-add constraints and indexes for drive_id
ALTER TABLE APPLICATION ADD CONSTRAINT fk_application_drive
    FOREIGN KEY (drive_id) REFERENCES PLACEMENT_DRIVE(drive_id) ON DELETE SET NULL;

ALTER TABLE APPLICATION ADD CONSTRAINT uq_application_student_drive 
    UNIQUE (student_id, drive_id);

ALTER TABLE APPLICATION ADD INDEX idx_application_drive (drive_id);
ALTER TABLE APPLICATION ADD INDEX idx_application_drive_status (drive_id, status);

-- Finally, we can remove the temp index if we want, or keep it for performance
-- Most SQL tools prefer keeping it if student_id is frequently queried alone.
-- ALTER TABLE APPLICATION DROP INDEX idx_application_student_temp;
