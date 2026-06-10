-- MySQL 8.x Complete Database Setup
-- Combines schema and all migrations up to 2026-04-05
-- This file can be used to create and initialize the entire database in one go

DROP DATABASE IF EXISTS ITP_DB;
CREATE DATABASE IF NOT EXISTS ITP_DB;
USE ITP_DB;
SET NAMES utf8mb4;

-- ============================================================
-- TABLE DEFINITIONS (Schema + Migrations)
-- ============================================================

CREATE TABLE class_section (
  id VARCHAR(36) PRIMARY KEY,
  department VARCHAR(255) NOT NULL,
  section VARCHAR(255) NOT NULL,
  year INT NOT NULL,
  CONSTRAINT uq_class_section UNIQUE (department, section, year)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE STUDENT (
  student_id INT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
  full_name VARCHAR(100) NOT NULL,
  onboarding_status VARCHAR(20) NOT NULL DEFAULT 'GUEST',
  phone VARCHAR(15) NULL,
  college_roll_no VARCHAR(20) NULL UNIQUE,
  department VARCHAR(60) NULL,
  class_section_id VARCHAR(36) NULL,
  year_of_study TINYINT UNSIGNED NULL,
  graduation_year YEAR NULL,
  cgpa DECIMAL(4,2) NULL,
  is_active BOOLEAN DEFAULT TRUE,
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  CONSTRAINT chk_student_year_of_study CHECK (year_of_study IS NULL OR year_of_study BETWEEN 1 AND 4),
  CONSTRAINT chk_student_cgpa CHECK (cgpa IS NULL OR cgpa BETWEEN 0.00 AND 10.00),
  CONSTRAINT fk_student_class_section FOREIGN KEY (class_section_id) REFERENCES class_section(id) ON DELETE SET NULL,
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

CREATE TABLE STUDENT_RESUME (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  student_id INT UNSIGNED NOT NULL,
  file_name VARCHAR(255) NOT NULL,
  file_type VARCHAR(50) NOT NULL,
  file_data LONGBLOB NOT NULL,
  file_size BIGINT NOT NULL,
  uploaded_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  CONSTRAINT uq_student_resume_student_id UNIQUE (student_id),
  CONSTRAINT fk_student_resume_student
    FOREIGN KEY (student_id) REFERENCES STUDENT(student_id) ON DELETE CASCADE,
  INDEX idx_student_resume_student_id (student_id)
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

CREATE TABLE ASSESSMENT_SCHEME (
  scheme_id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
  scheme_name VARCHAR(80) NOT NULL,
  subject_type VARCHAR(30) NOT NULL,
  cia1_max DECIMAL(5,2) NOT NULL DEFAULT 50.00,
  cia2_max DECIMAL(5,2) NOT NULL DEFAULT 50.00,
  practical_max DECIMAL(5,2) NOT NULL DEFAULT 0,
  final_max DECIMAL(5,2) NOT NULL DEFAULT 100.00,
  cia1_weight DECIMAL(6,2) NOT NULL DEFAULT 0,
  cia2_weight DECIMAL(6,2) NOT NULL DEFAULT 0,
  practical_weight DECIMAL(6,2) NOT NULL DEFAULT 0,
  final_weight DECIMAL(6,2) NOT NULL DEFAULT 0,
  pass_rules VARCHAR(500) NULL,
  is_active BOOLEAN NOT NULL DEFAULT TRUE,
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  CONSTRAINT uq_assessment_scheme_name_subject UNIQUE (scheme_name, subject_type),
  CONSTRAINT chk_assessment_scheme_max_non_negative CHECK (
    cia1_max >= 0 AND cia2_max >= 0 AND practical_max >= 0 AND final_max >= 0
  ),
  CONSTRAINT chk_assessment_scheme_weights_non_negative CHECK (
    cia1_weight >= 0 AND cia2_weight >= 0 AND practical_weight >= 0 AND final_weight >= 0
  ),
  INDEX idx_assessment_scheme_active (scheme_name, is_active)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE ACADEMIC_SEMESTER_RECORD (
  semester_record_id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
  student_id INT UNSIGNED NOT NULL,
  semester_no TINYINT UNSIGNED NOT NULL,
  academic_year YEAR NOT NULL,
  regulation VARCHAR(30) NULL,
  scheme_name VARCHAR(80) NOT NULL,
  status VARCHAR(20) NOT NULL DEFAULT 'draft',
  total_marks DECIMAL(8,2) NOT NULL DEFAULT 0.00,
  total_credits INT UNSIGNED NOT NULL DEFAULT 0,
  academic_score DECIMAL(5,2) NOT NULL DEFAULT 0.00,
  published_by VARCHAR(150) NULL,
  published_at DATETIME NULL,
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  CONSTRAINT fk_academic_semester_student
    FOREIGN KEY (student_id) REFERENCES STUDENT(student_id) ON DELETE CASCADE,
  CONSTRAINT uq_academic_semester_student_term UNIQUE (student_id, semester_no, academic_year),
  CONSTRAINT chk_academic_semester_no CHECK (semester_no BETWEEN 1 AND 12),
  CONSTRAINT chk_academic_semester_status CHECK (status IN ('draft', 'published', 'locked')),
  INDEX idx_academic_semester_student_status (student_id, status, academic_year, semester_no),
  INDEX idx_academic_semester_status_publish (status, published_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE ACADEMIC_SUBJECT_RECORD (
  subject_record_id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
  semester_record_id BIGINT UNSIGNED NOT NULL,
  subject_code VARCHAR(30) NOT NULL,
  subject_name VARCHAR(150) NOT NULL,
  subject_type VARCHAR(30) NOT NULL,
  credits TINYINT UNSIGNED NOT NULL,
  scheme_name VARCHAR(80) NOT NULL,
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  CONSTRAINT fk_academic_subject_semester
    FOREIGN KEY (semester_record_id) REFERENCES ACADEMIC_SEMESTER_RECORD(semester_record_id) ON DELETE CASCADE,
  CONSTRAINT uq_academic_subject_semester_code UNIQUE (semester_record_id, subject_code),
  CONSTRAINT chk_academic_subject_type CHECK (subject_type IN ('THEORY', 'PRACTICAL', 'THEORY_PRACTICAL')),
  CONSTRAINT chk_academic_subject_credits CHECK (credits > 0),
  INDEX idx_academic_subject_semester_type (semester_record_id, subject_type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE ACADEMIC_MARK_ENTRY (
  mark_entry_id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
  subject_record_id BIGINT UNSIGNED NOT NULL,
  cia1 DECIMAL(5,2) NULL,
  cia2 DECIMAL(5,2) NULL,
  practical_exam DECIMAL(5,2) NULL,
  final_exam DECIMAL(5,2) NULL,
  absent_cia1 BOOLEAN NOT NULL DEFAULT FALSE,
  absent_cia2 BOOLEAN NOT NULL DEFAULT FALSE,
  absent_practical BOOLEAN NOT NULL DEFAULT FALSE,
  absent_final BOOLEAN NOT NULL DEFAULT FALSE,
  remarks VARCHAR(500) NULL,
  subject_total DECIMAL(5,2) NOT NULL DEFAULT 0.00,
  entered_by VARCHAR(150) NOT NULL,
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  CONSTRAINT fk_academic_mark_subject
    FOREIGN KEY (subject_record_id) REFERENCES ACADEMIC_SUBJECT_RECORD(subject_record_id) ON DELETE CASCADE,
  CONSTRAINT uq_academic_mark_subject UNIQUE (subject_record_id),
  CONSTRAINT chk_academic_mark_non_negative CHECK (
    (cia1 IS NULL OR cia1 >= 0) AND
    (cia2 IS NULL OR cia2 >= 0) AND
    (practical_exam IS NULL OR practical_exam >= 0) AND
    (final_exam IS NULL OR final_exam >= 0)
  )
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE ACADEMIC_MARK_AUDIT_LOG (
  audit_id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
  semester_record_id BIGINT UNSIGNED NOT NULL,
  subject_record_id BIGINT UNSIGNED NULL,
  action VARCHAR(50) NOT NULL,
  actor_email VARCHAR(150) NOT NULL,
  old_payload JSON NULL,
  new_payload JSON NULL,
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_academic_audit_semester
    FOREIGN KEY (semester_record_id) REFERENCES ACADEMIC_SEMESTER_RECORD(semester_record_id) ON DELETE CASCADE,
  CONSTRAINT fk_academic_audit_subject
    FOREIGN KEY (subject_record_id) REFERENCES ACADEMIC_SUBJECT_RECORD(subject_record_id) ON DELETE SET NULL,
  INDEX idx_academic_audit_semester_created (semester_record_id, created_at),
  INDEX idx_academic_audit_subject_created (subject_record_id, created_at)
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
  company_expectations TEXT NULL,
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
  INDEX idx_round_drive (drive_id),
  INDEX idx_round_drive_order (drive_id, round_order)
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
  current_round_id INT UNSIGNED NULL,
  CONSTRAINT uq_application_student_drive UNIQUE (student_id, drive_id),
  CONSTRAINT fk_application_student
    FOREIGN KEY (student_id) REFERENCES STUDENT(student_id) ON DELETE CASCADE,
  CONSTRAINT fk_application_company
    FOREIGN KEY (company_id) REFERENCES COMPANY(company_id) ON DELETE CASCADE,
  CONSTRAINT fk_application_drive
    FOREIGN KEY (drive_id) REFERENCES PLACEMENT_DRIVE(drive_id) ON DELETE SET NULL,
  CONSTRAINT fk_application_current_round
    FOREIGN KEY (current_round_id) REFERENCES DRIVE_ROUND(round_id) ON DELETE SET NULL,
  INDEX idx_application_drive_status (drive_id, status),
  INDEX idx_application_drive (drive_id),
  INDEX idx_application_student (student_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE APPLICATION_ROUND_PROGRESS (
  progress_id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
  application_id INT UNSIGNED NOT NULL,
  round_id INT UNSIGNED NOT NULL,
  status VARCHAR(30) NOT NULL DEFAULT 'in_review',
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
  department VARCHAR(60) NOT NULL DEFAULT 'GEN',
  class_section_id VARCHAR(36) NULL UNIQUE,
  email VARCHAR(150) NOT NULL UNIQUE,
  password_hash VARCHAR(255) NOT NULL,
  is_active BOOLEAN DEFAULT TRUE,
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_faculty_mentor_class_section FOREIGN KEY (class_section_id) REFERENCES class_section(id) ON DELETE SET NULL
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

-- ============================================================
-- DATA NORMALIZATION & CLEANUP
-- ============================================================

-- Normalize student departments to short codes
UPDATE STUDENT
SET department = CASE UPPER(TRIM(COALESCE(department, '')))
  WHEN 'INFORMATION TECHNOLOGY' THEN 'IT'
  WHEN 'INFORMATION TECH' THEN 'IT'
  WHEN 'COMPUTER SCIENCE' THEN 'CSE'
  WHEN 'COMPUTER SCIENCE ENGINEERING' THEN 'CSE'
  WHEN 'COMPUTER SCIENCE AND ENGINEERING' THEN 'CSE'
  WHEN 'ELECTRONICS AND COMMUNICATION' THEN 'ECE'
  WHEN 'ELECTRONICS AND COMMUNICATION ENGINEERING' THEN 'ECE'
  ELSE UPPER(TRIM(department))
END
WHERE department IS NOT NULL AND TRIM(department) <> '';

-- Normalize mentor departments to short codes
UPDATE FACULTY_MENTOR
SET department = CASE UPPER(TRIM(COALESCE(department, '')))
  WHEN 'INFORMATION TECHNOLOGY' THEN 'IT'
  WHEN 'INFORMATION TECH' THEN 'IT'
  WHEN 'COMPUTER SCIENCE' THEN 'CSE'
  WHEN 'COMPUTER SCIENCE ENGINEERING' THEN 'CSE'
  WHEN 'COMPUTER SCIENCE AND ENGINEERING' THEN 'CSE'
  WHEN 'ELECTRONICS AND COMMUNICATION' THEN 'ECE'
  WHEN 'ELECTRONICS AND COMMUNICATION ENGINEERING' THEN 'ECE'
  ELSE UPPER(TRIM(department))
END
WHERE department IS NOT NULL AND TRIM(department) <> '';

-- Normalize placement-drive allowed department CSV values to short codes
UPDATE PLACEMENT_DRIVE
SET allowed_departments_csv = UPPER(
  TRIM(
    REPLACE(
      REPLACE(
        REPLACE(
          REPLACE(
            REPLACE(
              REPLACE(COALESCE(allowed_departments_csv, ''), 'Computer Science and Engineering', 'CSE'),
              'Computer Science Engineering', 'CSE'),
            'Computer Science', 'CSE'),
          'Information Technology', 'IT'),
        'Electronics and Communication Engineering', 'ECE'),
      'Electronics and Communication', 'ECE')
  )
)
WHERE allowed_departments_csv IS NOT NULL AND TRIM(allowed_departments_csv) <> '';

-- ============================================================
-- SEED DATA
-- ============================================================

SET FOREIGN_KEY_CHECKS = 0;
TRUNCATE TABLE class_section;
TRUNCATE TABLE APPLICATION_ROUND_PROGRESS;
TRUNCATE TABLE DRIVE_ROUND;
TRUNCATE TABLE PLACEMENT_DRIVE;
TRUNCATE TABLE PLACEMENT_CELL_USER;
TRUNCATE TABLE FACULTY_MENTOR;
TRUNCATE TABLE APPLICATION;
TRUNCATE TABLE APPLICATION_MENTOR_APPROVAL;
TRUNCATE TABLE ACADEMIC_MARK_AUDIT_LOG;
TRUNCATE TABLE ACADEMIC_MARK_ENTRY;
TRUNCATE TABLE ACADEMIC_SUBJECT_RECORD;
TRUNCATE TABLE ACADEMIC_SEMESTER_RECORD;
TRUNCATE TABLE ASSESSMENT_SCHEME;
TRUNCATE TABLE READINESS_SCORE;
TRUNCATE TABLE STUDENT_SKILL;
TRUNCATE TABLE DAILY_CODING_PROGRESS;
TRUNCATE TABLE LEETCODE_ACCOUNT;
TRUNCATE TABLE COMPANY;
TRUNCATE TABLE STUDENT_COLLEGE_EMAIL_AUTH;
TRUNCATE TABLE STUDENT_GITHUB_AUTH;
TRUNCATE TABLE STUDENT;
SET FOREIGN_KEY_CHECKS = 1;

INSERT INTO class_section (id, department, section, year) VALUES ('cs-uuid-dummy-itb', 'IT', 'B', 4);

INSERT INTO STUDENT (
  student_id, full_name, onboarding_status, phone, college_roll_no, department, class_section_id,
  year_of_study, graduation_year, cgpa, is_active, created_at, updated_at
) VALUES
  (1, 'Alice Johnson', 'COMPLETED', '9876543210', 'IT2026A01', 'IT', 'cs-uuid-dummy-itb', 4, 2026, 8.70, TRUE, '2025-08-01 09:00:00', '2026-02-20 10:00:00'),
  (2, 'Brian Kumar', 'COMPLETED', '9123456780', 'CSE2027B14', 'CSE', NULL, 3, 2027, 7.95, TRUE, '2025-08-02 10:30:00', '2026-02-21 11:10:00'),
  (3, 'Charu Patel', 'COMPLETED', NULL, 'ECE2026C07', 'ECE', NULL, 4, 2026, 9.10, TRUE, '2025-08-03 11:15:00', '2026-02-22 12:20:00'),
  (4, 'Github User', 'GUEST', '9998887770', NULL, NULL, "cs-uuid-dummy-itb", NULL, NULL, NULL, TRUE, '2026-03-01 10:00:00', '2026-03-01 10:00:00');

INSERT INTO STUDENT_GITHUB_AUTH (student_id, github_id, github_username, email) VALUES
  (1, 'gh_alice', 'alice_gh', 'alice@personal.com'),
  (2, 'gh_brian', 'brian_gh', 'brian@personal.com'),
  (3, 'gh_charu', 'charu_gh', 'charu@personal.com'),
  (4, 'gh_12345', 'ghuser_demo', 'gh.user@personal.com');

INSERT INTO STUDENT_COLLEGE_EMAIL_AUTH (student_id, college_email, google_sub) VALUES
  (1, 'alice@skcet.ac.in', 'google_sub_alice_001'),
  (2, 'brian@skcet.ac.in', 'google_sub_brian_002'),
  (3, 'charu@skcet.ac.in', 'google_sub_charu_003');

INSERT INTO COMPANY (
  company_id, company_name, industry, website_url, recruiter_email, created_at
) VALUES
  (1, 'Asteria Tech', 'Product', 'https://asteria.example.com', 'recruiting@asteria.example.com', '2026-01-10 09:00:00'),
  (2, 'NexFin Labs', 'Fintech', 'https://nexfin.example.com', 'talent@nexfin.example.com', '2026-01-11 09:30:00'),
  (3, 'CloudOrbit Systems', 'SaaS', 'https://cloudorbit.example.com', 'jobs@cloudorbit.example.com', '2026-01-12 10:00:00');

INSERT INTO PLACEMENT_CELL_USER (
  placement_user_id, full_name, email, password_hash, is_active, created_at
) VALUES
  (1, 'Placement Cell Admin', 'placement@skcet.ac.in', '{bcrypt}$2a$10$ZX4HDcj4JIOCycBzN0NNvOUPE6N.X5Awde6eMwveT9zALD1tmfXIS', TRUE, '2026-02-01 09:10:00');

INSERT INTO PLACEMENT_DRIVE (
  drive_id, company_id, created_by_user_id, title, job_role, description, company_expectations, location,
  job_type, stipend_range, min_cgpa, min_readiness_score, graduation_year,
  allowed_departments_csv, required_skills_csv, application_deadline, status, is_published, mentor_approval_required, created_at
) VALUES
  (1, 1, 1, 'Asteria Mega Drive 2026', 'Backend Engineer Intern', 'Build scalable Java backend services.', 'Strong fundamentals in OOP and design patterns', 'Coimbatore', 'INTERNSHIP', '25k-35k', 7.00, 70.00, 2026, 'IT, CSE', 'Java, Spring Boot, SQL', '2027-03-31 23:59:00', 'PUBLISHED', TRUE, FALSE, '2026-02-01 10:00:00'),
  (2, 2, 1, 'NexFin Frontend Hiring', 'Frontend Developer Intern', 'Develop responsive user interfaces with React.', 'Experience with modern CSS frameworks preferred', 'Remote', 'INTERNSHIP', '20k-30k', 6.50, 55.00, 2027, 'CSE, IT', 'React, JavaScript, CSS', '2027-03-28 23:59:00', 'PUBLISHED', TRUE, FALSE, '2026-02-02 10:15:00'),
  (3, 3, 1, 'Orbit Cloud Internship', 'Cloud Platform Intern', 'Work on cloud services and distributed systems.', 'Understanding of microservices architecture required', 'Bengaluru', 'INTERNSHIP', '30k-40k', 8.00, 80.00, 2026, 'IT, ECE', 'System Design, Docker, Linux', '2027-04-05 23:59:00', 'PUBLISHED', TRUE, TRUE, '2026-02-03 10:30:00');

INSERT INTO LEETCODE_ACCOUNT (
  account_id, student_id, leetcode_username, is_verified,
  total_solved_cache, last_synced_at, created_at
) VALUES
  (1, 1, 'alice', TRUE, 420, '2026-02-20 08:30:00', '2025-08-05 09:00:00'),
  (2, 2, 'brian_algo', TRUE, 245, '2026-02-20 08:45:00', '2025-08-05 09:05:00'),
  (3, 3, 'charu_dp', TRUE, 515, '2026-02-20 09:00:00', '2025-08-05 09:10:00');

INSERT INTO DAILY_CODING_PROGRESS (
  progress_id, account_id, student_id, progress_date, problems_solved_today,
  easy_solved_total, medium_solved_total, hard_solved_total,
  total_accepted_submissions, total_submissions,
  current_streak, longest_streak, active_days_365, active_days_30,
  easy_beats_percentage, medium_beats_percentage, hard_beats_percentage,
  contest_rating, created_at
) VALUES
  (1, 1, 1, '2026-02-19', 4, 180, 190, 44, 414, 800, 9, 12, 100, 15, 95.50, 92.10, 85.00, 1820, '2026-02-19 23:00:00'),
  (2, 1, 1, '2026-02-20', 6, 182, 194, 44, 420, 810, 10, 12, 101, 16, 95.80, 92.50, 85.00, 1835, '2026-02-20 23:00:00'),
  (3, 2, 2, '2026-02-19', 2, 120, 105, 18, 243, 600, 4, 8, 80, 10, 85.00, 75.20, 60.00, 1560, '2026-02-19 23:05:00'),
  (4, 2, 2, '2026-02-20', 3, 121, 107, 20, 248, 605, 5, 8, 81, 11, 85.50, 76.00, 62.00, 1572, '2026-02-20 23:05:00'),
  (5, 3, 3, '2026-02-19', 5, 210, 235, 66, 511, 900, 13, 20, 150, 25, 99.10, 98.50, 95.00, 1965, '2026-02-19 23:10:00'),
  (6, 3, 3, '2026-02-20', 7, 212, 240, 67, 519, 910, 14, 20, 151, 26, 99.20, 98.70, 95.50, 1980, '2026-02-20 23:10:00');

INSERT INTO STUDENT_SKILL (
  skill_id, student_id, skill_name, category, proficiency_level,
  is_verified, source, updated_at
) VALUES
  (1, 1, 'Dynamic Programming', 'DSA', 3, TRUE, 'leetcode_tag', '2026-02-20 10:00:00'),
  (2, 1, 'React', 'Web Dev', 2, FALSE, 'self_reported', '2026-02-20 10:05:00'),
  (3, 2, 'SQL', 'Database', 2, TRUE, 'internal_test', '2026-02-20 10:10:00'),
  (4, 2, 'Graphs', 'DSA', 2, FALSE, 'self_reported', '2026-02-20 10:15:00'),
  (5, 3, 'System Design', 'CS Fundamentals', 3, TRUE, 'internal_test', '2026-02-20 10:20:00'),
  (6, 3, 'Operating Systems', 'CS Fundamentals', 2, TRUE, 'internal_test', '2026-02-20 10:25:00');

INSERT INTO READINESS_SCORE (
  score_id, student_id, total_score, dsa_score, consistency_score,
  academic_score, skill_score, score_formula_version, computed_at
) VALUES
  (1, 1, 82.40, 88.00, 73.33, 87.00, 70.00, 'v1.3 (PRI)', '2026-02-19 23:30:00'),
  (2, 1, 84.20, 90.00, 76.67, 87.00, 70.00, 'v1.3 (PRI)', '2026-02-20 23:30:00'),
  (3, 2, 68.60, 69.00, 56.67, 79.50, 60.00, 'v1.3 (PRI)', '2026-02-20 23:35:00'),
  (4, 3, 90.10, 96.00, 86.67, 91.00, 80.00, 'v1.3 (PRI)', '2026-02-20 23:40:00');

INSERT INTO ASSESSMENT_SCHEME (
  scheme_id, scheme_name, subject_type,
  cia1_max, cia2_max, practical_max, final_max,
  cia1_weight, cia2_weight, practical_weight, final_weight,
  pass_rules, is_active
) VALUES
  (1, 'SKCET_DEFAULT_2026', 'THEORY', 50.00, 50.00, 0.00, 100.00, 15.00, 15.00, 0.00, 70.00, 'Pass if final_exam >= 40 and overall >= 50', TRUE),
  (2, 'SKCET_DEFAULT_2026', 'PRACTICAL', 50.00, 50.00, 100.00, 100.00, 15.00, 15.00, 35.00, 35.00, 'Pass if practical_exam + final_exam >= 50', TRUE),
  (3, 'SKCET_DEFAULT_2026', 'THEORY_PRACTICAL', 50.00, 50.00, 100.00, 100.00, 10.00, 10.00, 20.00, 60.00, 'Pass if final_exam >= 40 and overall >= 50', TRUE);

INSERT INTO ACADEMIC_SEMESTER_RECORD (
  semester_record_id, student_id, semester_no, academic_year, regulation, scheme_name,
  status, total_marks, total_credits, academic_score, published_by, published_at, created_at, updated_at
) VALUES
  (1, 1, 5, 2025, 'R2021', 'SKCET_DEFAULT_2026', 'published', 252.25, 11, 76.81, 'mentor1@skcet.ac.in', '2026-02-20 18:30:00', '2026-02-19 17:30:00', '2026-02-20 18:30:00'),
  (2, 2, 4, 2025, 'R2021', 'SKCET_DEFAULT_2026', 'draft', 154.75, 7, 77.32, NULL, NULL, '2026-02-20 17:00:00', '2026-02-20 17:45:00');

INSERT INTO ACADEMIC_SUBJECT_RECORD (
  subject_record_id, semester_record_id, subject_code, subject_name, subject_type, credits, scheme_name, created_at, updated_at
) VALUES
  (1, 1, 'CS501', 'Compiler Design', 'THEORY', 4, 'SKCET_DEFAULT_2026', '2026-02-19 17:40:00', '2026-02-20 18:30:00'),
  (2, 1, 'CS502', 'Database Internals', 'THEORY', 4, 'SKCET_DEFAULT_2026', '2026-02-19 17:45:00', '2026-02-20 18:30:00'),
  (3, 1, 'CS503', 'Cloud Lab', 'PRACTICAL', 3, 'SKCET_DEFAULT_2026', '2026-02-19 17:50:00', '2026-02-20 18:30:00'),
  (4, 2, 'CS401', 'Operating Systems', 'THEORY', 4, 'SKCET_DEFAULT_2026', '2026-02-20 17:05:00', '2026-02-20 17:45:00'),
  (5, 2, 'CS402', 'Microprocessors Lab', 'PRACTICAL', 3, 'SKCET_DEFAULT_2026', '2026-02-20 17:10:00', '2026-02-20 17:45:00');

INSERT INTO ACADEMIC_MARK_ENTRY (
  mark_entry_id, subject_record_id,
  cia1, cia2, practical_exam, final_exam,
  absent_cia1, absent_cia2, absent_practical, absent_final,
  remarks, subject_total, entered_by, created_at, updated_at
) VALUES
  (1, 1, 17.00, 16.00, NULL, 78.00, FALSE, FALSE, FALSE, FALSE, 'Strong analytical performance', 76.10, 'mentor1@skcet.ac.in', '2026-02-19 18:00:00', '2026-02-20 18:20:00'),
  (2, 2, 15.00, 17.00, NULL, 74.00, FALSE, FALSE, FALSE, FALSE, NULL, 72.80, 'mentor1@skcet.ac.in', '2026-02-19 18:05:00', '2026-02-20 18:20:00'),
  (3, 3, 18.00, 18.00, 44.00, 40.00, FALSE, FALSE, FALSE, FALSE, 'Excellent lab execution', 84.50, 'mentor1@skcet.ac.in', '2026-02-19 18:10:00', '2026-02-20 18:20:00'),
  (4, 4, 14.00, 15.00, NULL, 72.00, FALSE, FALSE, FALSE, FALSE, NULL, 70.95, 'mentor2@skcet.ac.in', '2026-02-20 17:15:00', '2026-02-20 17:40:00'),
  (5, 5, 16.00, 15.00, 38.00, 36.00, FALSE, FALSE, FALSE, FALSE, 'Draft pending verification', 84.10, 'mentor2@skcet.ac.in', '2026-02-20 17:20:00', '2026-02-20 17:40:00');

INSERT INTO ACADEMIC_MARK_AUDIT_LOG (
  audit_id, semester_record_id, subject_record_id, action, actor_email, old_payload, new_payload, created_at
) VALUES
  (1, 1, NULL, 'PUBLISH', 'mentor1@skcet.ac.in', '{"status":"draft"}', '{"status":"published"}', '2026-02-20 18:30:00');

INSERT INTO APPLICATION (
  application_id, student_id, company_id, drive_id, status, readiness_score_at_apply,
  applied_at, updated_at, notes
) VALUES
  (1, 1, 1, 1, 'SHORTLISTED', 84.20, '2026-02-21 09:00:00', '2026-02-22 14:30:00', 'Strong DSA profile, proceed to technical round.'),
  (2, 1, 2, 2, 'INTERVIEWED', 84.20, '2026-02-21 10:00:00', '2026-02-23 12:15:00', 'Frontend interview completed; awaiting decision.'),
  (3, 2, 3, 3, 'pending_mentor_approval', 68.60, '2026-02-21 11:00:00', '2026-02-21 11:00:00', 'Awaiting mentor review.'),
  (4, 3, 3, 3, 'PLACED', 90.10, '2026-02-21 12:00:00', '2026-02-24 16:45:00', 'Selected after final round.');

INSERT INTO FACULTY_MENTOR (
  mentor_id, full_name, department, class_section_id, email, password_hash, is_active, created_at
) VALUES
  (1, 'Dr. Priya Raman', 'IT', 'cs-uuid-dummy-itb', 'mentor1@skcet.ac.in', '{bcrypt}$2a$10$ZX4HDcj4JIOCycBzN0NNvOUPE6N.X5Awde6eMwveT9zALD1tmfXIS', TRUE, '2026-02-01 09:00:00'),
  (2, 'Dr. Karthik Raj', 'CSE', NULL, 'mentor2@skcet.ac.in', '{bcrypt}$2a$10$ZX4HDcj4JIOCycBzN0NNvOUPE6N.X5Awde6eMwveT9zALD1tmfXIS', TRUE, '2026-02-01 09:05:00');

INSERT INTO APPLICATION_MENTOR_APPROVAL (
  approval_id, application_id, mentor_id, decision_status, remarks, decided_at, created_at, updated_at
) VALUES
  (1, 3, 2, 'pending', NULL, NULL, '2026-02-21 11:05:00', '2026-02-21 11:05:00');
