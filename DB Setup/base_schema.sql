-- MySQL 8.x schema generated from base_schema.json (v1.1-MVP)
-- Project: Skill Progress Tracking & Placement Readiness Platform
DROP DATABASE IF EXISTS ITP_DB;
CREATE DATABASE IF NOT EXISTS ITP_DB;
USE ITP_DB;
SET NAMES utf8mb4;

CREATE TABLE STUDENT (
  student_id INT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
  full_name VARCHAR(100) NOT NULL,
  onboarding_status VARCHAR(20) NOT NULL DEFAULT 'GUEST',
  phone VARCHAR(15) NULL,
  college_roll_no VARCHAR(20) NULL UNIQUE,
  department VARCHAR(60) NULL,
  year_of_study TINYINT UNSIGNED NULL,
  graduation_year YEAR NULL,
  cgpa DECIMAL(4,2) NULL,
  is_active BOOLEAN DEFAULT TRUE,
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  CONSTRAINT chk_student_year_of_study CHECK (year_of_study IS NULL OR year_of_study BETWEEN 1 AND 4),
  CONSTRAINT chk_student_cgpa CHECK (cgpa IS NULL OR cgpa BETWEEN 0.00 AND 10.00),
  INDEX idx_student_department_graduation_year (department, graduation_year)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE STUDENT_GITHUB_AUTH (
  student_id INT UNSIGNED PRIMARY KEY,
  github_id VARCHAR(50) NOT NULL UNIQUE,
  github_username VARCHAR(100) NOT NULL,
  email VARCHAR(150) NULL,
  updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  CONSTRAINT fk_github_auth_student FOREIGN KEY (student_id) REFERENCES STUDENT(student_id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE STUDENT_COLLEGE_EMAIL_AUTH (
  student_id INT UNSIGNED PRIMARY KEY,
  college_email VARCHAR(150) NOT NULL UNIQUE,
  google_sub VARCHAR(100) NOT NULL UNIQUE,
  updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  CONSTRAINT fk_college_email_auth_student FOREIGN KEY (student_id) REFERENCES STUDENT(student_id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE LEETCODE_ACCOUNT (
  account_id INT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
  student_id INT UNSIGNED NOT NULL UNIQUE,
  leetcode_username VARCHAR(100) NOT NULL UNIQUE,
  is_verified BOOLEAN DEFAULT FALSE,
  total_solved_cache SMALLINT UNSIGNED DEFAULT 0,
  last_synced_at DATETIME NULL,
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_leetcode_account_student
    FOREIGN KEY (student_id) REFERENCES STUDENT(student_id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE DAILY_CODING_PROGRESS (
  progress_id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
  account_id INT UNSIGNED NOT NULL,
  student_id INT UNSIGNED NOT NULL,
  progress_date DATE NOT NULL,
  problems_solved_today SMALLINT UNSIGNED DEFAULT 0,
  easy_solved_total SMALLINT UNSIGNED DEFAULT 0,
  medium_solved_total SMALLINT UNSIGNED DEFAULT 0,
  hard_solved_total SMALLINT UNSIGNED DEFAULT 0,
  total_accepted_submissions SMALLINT UNSIGNED DEFAULT 0,
  total_submissions SMALLINT UNSIGNED DEFAULT 0,
  current_streak SMALLINT UNSIGNED DEFAULT 0,
  longest_streak SMALLINT UNSIGNED DEFAULT 0,
  active_days_365 SMALLINT UNSIGNED DEFAULT 0,
  active_days_30 SMALLINT UNSIGNED DEFAULT 0,
  total_active_days SMALLINT UNSIGNED DEFAULT 0,
  total_days_span SMALLINT UNSIGNED DEFAULT 0,
  average_gap DOUBLE DEFAULT 0.0,
  total_problems_solved SMALLINT UNSIGNED DEFAULT 0,
  easy_beats_percentage DECIMAL(8,2) DEFAULT 0.00,
  medium_beats_percentage DECIMAL(8,2) DEFAULT 0.00,
  hard_beats_percentage DECIMAL(8,2) DEFAULT 0.00,
  contest_rating SMALLINT UNSIGNED NULL,
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT uq_daily_progress_account_date UNIQUE (account_id, progress_date),
  CONSTRAINT fk_daily_progress_account
    FOREIGN KEY (account_id) REFERENCES LEETCODE_ACCOUNT(account_id) ON DELETE CASCADE,
  CONSTRAINT fk_daily_progress_student
    FOREIGN KEY (student_id) REFERENCES STUDENT(student_id),
  INDEX idx_daily_progress_student_date (student_id, progress_date),
  INDEX idx_daily_progress_date (progress_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE STUDENT_SKILL (
  skill_id INT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
  student_id INT UNSIGNED NOT NULL,
  skill_name VARCHAR(80) NOT NULL,
  category VARCHAR(40) NOT NULL,
  proficiency_level TINYINT UNSIGNED NOT NULL DEFAULT 1,
  is_verified BOOLEAN DEFAULT FALSE,
  source VARCHAR(50) DEFAULT 'self_reported',
  updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  CONSTRAINT uq_student_skill UNIQUE (student_id, skill_name),
  CONSTRAINT fk_student_skill_student
    FOREIGN KEY (student_id) REFERENCES STUDENT(student_id) ON DELETE CASCADE,
  CONSTRAINT chk_student_skill_proficiency CHECK (proficiency_level BETWEEN 1 AND 3),
  INDEX idx_student_skill_name_verified (skill_name, is_verified)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE READINESS_SCORE (
  score_id INT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
  student_id INT UNSIGNED NOT NULL,
  total_score DECIMAL(5,2) NOT NULL,
  dsa_score DECIMAL(5,2) NOT NULL,
  consistency_score DECIMAL(5,2) NOT NULL,
  academic_score DECIMAL(5,2) NOT NULL,
  skill_score DECIMAL(5,2) NOT NULL,
  score_formula_version VARCHAR(20) DEFAULT 'v1.3 (PRI)',
  computed_at DATETIME DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_readiness_score_student
    FOREIGN KEY (student_id) REFERENCES STUDENT(student_id) ON DELETE CASCADE,
#   CONSTRAINT chk_readiness_total_score CHECK (total_score BETWEEN 0.00 AND 100.00),
#   CONSTRAINT chk_readiness_dsa_score CHECK (dsa_score BETWEEN 0.00 AND 100.00),
#   CONSTRAINT chk_readiness_consistency_score CHECK (consistency_score BETWEEN 0.00 AND 100.00),
#   CONSTRAINT chk_readiness_academic_score CHECK (academic_score BETWEEN 0.00 AND 100.00),
#   CONSTRAINT chk_readiness_skill_score CHECK (skill_score BETWEEN 0.00 AND 100.00),
  INDEX idx_readiness_student_computed_at (student_id, computed_at),
  INDEX idx_readiness_total_score (total_score)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE COMPANY (
  company_id INT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
  company_name VARCHAR(100) NOT NULL UNIQUE,
  industry VARCHAR(60) NULL,
  website_url VARCHAR(255) NULL,
  min_cgpa_required DECIMAL(4,2) DEFAULT 6.00,
  min_readiness_score DECIMAL(5,2) DEFAULT 50.00,
  required_skills_csv TEXT NULL,
  recruiter_email VARCHAR(150) NULL,
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT chk_company_min_cgpa CHECK (min_cgpa_required BETWEEN 0.00 AND 10.00),
  CONSTRAINT chk_company_min_readiness CHECK (min_readiness_score BETWEEN 0.00 AND 100.00)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE OPPORTUNITY (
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

CREATE TABLE APPLICATION (
  application_id INT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
  student_id INT UNSIGNED NOT NULL,
  company_id INT UNSIGNED NOT NULL,
  opportunity_id INT UNSIGNED NULL,
  status VARCHAR(20) DEFAULT 'applied',
  readiness_score_at_apply DECIMAL(5,2) NULL,
  applied_at DATETIME DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  notes TEXT NULL,
  CONSTRAINT uq_application_student_company UNIQUE (student_id, company_id),
  CONSTRAINT fk_application_student
    FOREIGN KEY (student_id) REFERENCES STUDENT(student_id) ON DELETE CASCADE,
  CONSTRAINT fk_application_company
    FOREIGN KEY (company_id) REFERENCES COMPANY(company_id) ON DELETE CASCADE,
  CONSTRAINT fk_application_opportunity
    FOREIGN KEY (opportunity_id) REFERENCES OPPORTUNITY(opportunity_id) ON DELETE SET NULL,
  CONSTRAINT chk_application_status
    CHECK (status IN ('applied', 'shortlisted', 'interviewed', 'selected', 'rejected')),
  CONSTRAINT chk_application_readiness_at_apply
    CHECK (readiness_score_at_apply IS NULL OR readiness_score_at_apply BETWEEN 0.00 AND 100.00),
  INDEX idx_application_company_status (company_id, status),
  INDEX idx_application_opportunity (opportunity_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE FACULTY_MENTOR (
  mentor_id INT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
  full_name VARCHAR(100) NOT NULL,
  department VARCHAR(60) NULL,
  email VARCHAR(150) NOT NULL UNIQUE,
  password_hash VARCHAR(255) NOT NULL,
  is_active BOOLEAN DEFAULT TRUE,
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE PLACEMENT_CELL_USER (
  placement_user_id INT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
  full_name VARCHAR(100) NOT NULL,
  email VARCHAR(150) NOT NULL UNIQUE,
  password_hash VARCHAR(255) NOT NULL,
  is_active BOOLEAN DEFAULT TRUE,
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
