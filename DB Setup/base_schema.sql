-- MySQL 8.x schema generated from base_schema.json (v1.2-Refactored)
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
  INDEX idx_readiness_student_computed_at (student_id, computed_at),
  INDEX idx_readiness_total_score (total_score)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE COMPANY (
  company_id INT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
  company_name VARCHAR(100) NOT NULL UNIQUE,
  industry VARCHAR(60) NULL,
  website_url VARCHAR(255) NULL,
  recruiter_email VARCHAR(150) NULL,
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
  required_skills VARCHAR(500) NULL,
  application_deadline DATETIME NULL,
  drive_date DATETIME NULL,
  status ENUM('DRAFT', 'PUBLISHED', 'IN_PROGRESS', 'COMPLETED', 'CLOSED', 'CANCELLED') DEFAULT 'DRAFT',
  is_published BOOLEAN DEFAULT FALSE,
  mentor_approval_required BOOLEAN NOT NULL DEFAULT TRUE,
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  CONSTRAINT fk_drive_company FOREIGN KEY (company_id) REFERENCES COMPANY(company_id) ON DELETE CASCADE,
  CONSTRAINT fk_drive_created_by FOREIGN KEY (created_by_user_id) REFERENCES PLACEMENT_CELL_USER(placement_user_id) ON DELETE SET NULL,
  INDEX idx_drive_company (company_id),
  INDEX idx_drive_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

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

CREATE TABLE APPLICATION (
  application_id INT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
  student_id INT UNSIGNED NOT NULL,
  company_id INT UNSIGNED NOT NULL,
  drive_id INT UNSIGNED NULL,
  status VARCHAR(40) DEFAULT 'APPLIED',
  readiness_score_at_apply DECIMAL(5,2) NULL,
  applied_at DATETIME DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  notes TEXT NULL,
  CONSTRAINT uq_application_student_drive UNIQUE (student_id, drive_id),
  CONSTRAINT fk_application_student
    FOREIGN KEY (student_id) REFERENCES STUDENT(student_id) ON DELETE CASCADE,
  CONSTRAINT fk_application_company
    FOREIGN KEY (company_id) REFERENCES COMPANY(company_id) ON DELETE CASCADE,
  CONSTRAINT fk_application_drive
    FOREIGN KEY (drive_id) REFERENCES PLACEMENT_DRIVE(drive_id) ON DELETE SET NULL,
  INDEX idx_application_drive_status (drive_id, status),
  INDEX idx_application_drive (drive_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE APPLICATION_ROUND_PROGRESS (
  progress_id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
  application_id INT UNSIGNED NOT NULL,
  round_id INT UNSIGNED NOT NULL,
  status VARCHAR(20) NOT NULL DEFAULT 'in_review',
  notes TEXT NULL,
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  CONSTRAINT uq_application_round_progress UNIQUE (application_id, round_id),
  CONSTRAINT fk_round_progress_application
    FOREIGN KEY (application_id) REFERENCES APPLICATION(application_id) ON DELETE CASCADE,
  CONSTRAINT fk_round_progress_round
    FOREIGN KEY (round_id) REFERENCES DRIVE_ROUND(round_id) ON DELETE CASCADE,
  INDEX idx_round_progress_application_status (application_id, status),
  INDEX idx_round_progress_round (round_id)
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

CREATE TABLE STUDENT_MENTOR_ASSIGNMENT (
  assignment_id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
  student_id INT UNSIGNED NOT NULL,
  mentor_id INT UNSIGNED NOT NULL,
  assigned_by_user_id INT UNSIGNED NULL,
  is_active BOOLEAN NOT NULL DEFAULT TRUE,
  assigned_at DATETIME DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  CONSTRAINT uq_student_mentor_assignment_student UNIQUE (student_id),
  CONSTRAINT fk_student_mentor_assignment_student
    FOREIGN KEY (student_id) REFERENCES STUDENT(student_id) ON DELETE CASCADE,
  CONSTRAINT fk_student_mentor_assignment_mentor
    FOREIGN KEY (mentor_id) REFERENCES FACULTY_MENTOR(mentor_id) ON DELETE RESTRICT,
  CONSTRAINT fk_student_mentor_assignment_assigned_by
    FOREIGN KEY (assigned_by_user_id) REFERENCES PLACEMENT_CELL_USER(placement_user_id) ON DELETE SET NULL,
  INDEX idx_student_mentor_assignment_mentor_active (mentor_id, is_active)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE APPLICATION_MENTOR_APPROVAL (
  approval_id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
  application_id INT UNSIGNED NOT NULL,
  mentor_id INT UNSIGNED NOT NULL,
  decision_status VARCHAR(30) NOT NULL DEFAULT 'pending',
  remarks TEXT NULL,
  decided_at DATETIME NULL,
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  CONSTRAINT uq_application_mentor_approval_application UNIQUE (application_id),
  CONSTRAINT fk_application_mentor_approval_application
    FOREIGN KEY (application_id) REFERENCES APPLICATION(application_id) ON DELETE CASCADE,
  CONSTRAINT fk_application_mentor_approval_mentor
    FOREIGN KEY (mentor_id) REFERENCES FACULTY_MENTOR(mentor_id) ON DELETE RESTRICT,
  INDEX idx_application_mentor_approval_mentor_status (mentor_id, decision_status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
