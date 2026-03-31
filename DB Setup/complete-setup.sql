-- MySQL 8.x Complete Database Setup
-- Combines schema and seed data for Internship Training & Placement Platform
-- Includes all migrations up to 2026-03-25
-- This file can be used to create and initialize the entire database in one go

DROP DATABASE IF EXISTS ITP_DB;
CREATE DATABASE IF NOT EXISTS ITP_DB;
USE ITP_DB;
SET NAMES utf8mb4;

-- ============================================================
-- SCHEMA DEFINITIONS
-- ============================================================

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

-- ============================================================
-- SEED DATA
-- ============================================================

-- Make the seed script re-runnable by truncating all tables
SET FOREIGN_KEY_CHECKS = 0;
TRUNCATE TABLE DRIVE_ROUND;
TRUNCATE TABLE APPLICATION_ROUND_PROGRESS;
TRUNCATE TABLE APPLICATION_MENTOR_APPROVAL;
TRUNCATE TABLE STUDENT_MENTOR_ASSIGNMENT;
TRUNCATE TABLE PLACEMENT_DRIVE;
TRUNCATE TABLE PLACEMENT_CELL_USER;
TRUNCATE TABLE FACULTY_MENTOR;
TRUNCATE TABLE APPLICATION;
TRUNCATE TABLE READINESS_SCORE;
TRUNCATE TABLE STUDENT_SKILL;
TRUNCATE TABLE DAILY_CODING_PROGRESS;
TRUNCATE TABLE LEETCODE_ACCOUNT;
TRUNCATE TABLE COMPANY;
TRUNCATE TABLE STUDENT_RESUME;
TRUNCATE TABLE STUDENT_COLLEGE_EMAIL_AUTH;
TRUNCATE TABLE STUDENT_GITHUB_AUTH;
TRUNCATE TABLE STUDENT;
SET FOREIGN_KEY_CHECKS = 1;

INSERT INTO STUDENT (
  student_id, full_name, onboarding_status, phone, college_roll_no, department,
  year_of_study, graduation_year, cgpa, is_active, created_at, updated_at
) VALUES
  (1, 'Alice Johnson', 'COMPLETED', '9876543210', 'IT2026A01', 'Information Technology', 4, 2026, 8.70, TRUE, '2025-08-01 09:00:00', '2026-02-20 10:00:00'),
  (2, 'Brian Kumar', 'COMPLETED', '9123456780', 'CSE2027B14', 'Computer Science', 3, 2027, 7.95, TRUE, '2025-08-02 10:30:00', '2026-02-21 11:10:00'),
  (3, 'Charu Patel', 'COMPLETED', NULL, 'ECE2026C07', 'Electronics and Communication', 4, 2026, 9.10, TRUE, '2025-08-03 11:15:00', '2026-02-22 12:20:00'),
  (4, 'Github User', 'GUEST', '9998887770', NULL, NULL, NULL, NULL, NULL, TRUE, '2026-03-01 10:00:00', '2026-03-01 10:00:00');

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
  drive_id, company_id, created_by_user_id, title, job_role, description, location,
  job_type, stipend_range, min_cgpa, min_readiness_score, graduation_year,
  allowed_departments_csv, required_skills_csv, application_deadline, status, is_published, mentor_approval_required, created_at
) VALUES
  (1, 1, 1, 'Asteria Mega Drive 2026', 'Backend Engineer Intern', 'Build scalable Java backend services.', 'Coimbatore', 'INTERNSHIP', '25k-35k', 7.00, 70.00, 2026, 'Information Technology, Computer Science', 'Java, Spring Boot, SQL', '2026-03-31 23:59:00', 'PUBLISHED', TRUE, FALSE, '2026-02-01 10:00:00'),
  (2, 2, 1, 'NexFin Frontend Hiring', 'Frontend Developer Intern', 'Develop responsive user interfaces with React.', 'Remote', 'INTERNSHIP', '20k-30k', 6.50, 55.00, 2027, 'Computer Science, Information Technology', 'React, JavaScript, CSS', '2026-03-28 23:59:00', 'PUBLISHED', TRUE, FALSE, '2026-02-02 10:15:00'),
  (3, 3, 1, 'Orbit Cloud Internship', 'Cloud Platform Intern', 'Work on cloud services and distributed systems.', 'Bengaluru', 'INTERNSHIP', '30k-40k', 8.00, 80.00, 2026, 'Information Technology, Electronics and Communication', 'System Design, Docker, Linux', '2026-04-05 23:59:00', 'PUBLISHED', TRUE, TRUE, '2026-02-03 10:30:00');

INSERT INTO DRIVE_ROUND (
  round_id, drive_id, round_name, round_type, round_order, scheduled_at, venue_or_link
) VALUES
  (1, 1, 'Aptitude Test', 'APTITUDE', 1, '2026-04-05 10:00:00', 'Online Portal'),
  (2, 1, 'Technical Interview 1', 'TECHNICAL_INTERVIEW', 2, '2026-04-10 11:00:00', 'Google Meet'),
  (3, 2, 'Coding Challenge', 'CODING', 1, '2026-04-02 14:00:00', 'HackerRank Link');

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

INSERT INTO APPLICATION (
  application_id, student_id, company_id, drive_id, status, readiness_score_at_apply,
  applied_at, updated_at, notes
) VALUES
  (1, 1, 1, 1, 'SHORTLISTED', 84.20, '2026-02-21 09:00:00', '2026-02-22 14:30:00', 'Strong DSA profile, proceed to technical round.'),
  (2, 1, 2, 2, 'INTERVIEWED', 84.20, '2026-02-21 10:00:00', '2026-02-23 12:15:00', 'Frontend interview completed; awaiting decision.'),
  (3, 2, 3, 3, 'pending_mentor_approval', 68.60, '2026-02-21 11:00:00', '2026-02-21 11:00:00', 'Awaiting mentor review.'),
  (4, 3, 3, 3, 'SELECTED', 90.10, '2026-02-21 12:00:00', '2026-02-24 16:45:00', 'Selected after final round.');

INSERT INTO FACULTY_MENTOR (
  mentor_id, full_name, department, email, password_hash, is_active, created_at
) VALUES
  (1, 'Dr. Priya Raman', 'Information Technology', 'mentor1@skcet.ac.in', '{bcrypt}$2a$10$ZX4HDcj4JIOCycBzN0NNvOUPE6N.X5Awde6eMwveT9zALD1tmfXIS', TRUE, '2026-02-01 09:00:00'),
  (2, 'Dr. Karthik Raj', 'Computer Science', 'mentor2@skcet.ac.in', '{bcrypt}$2a$10$ZX4HDcj4JIOCycBzN0NNvOUPE6N.X5Awde6eMwveT9zALD1tmfXIS', TRUE, '2026-02-01 09:05:00');

INSERT INTO STUDENT_MENTOR_ASSIGNMENT (
  assignment_id, student_id, mentor_id, assigned_by_user_id, is_active, assigned_at, updated_at
) VALUES
  (1, 1, 1, 1, TRUE, '2026-02-05 09:00:00', '2026-02-05 09:00:00'),
  (2, 2, 2, 1, TRUE, '2026-02-05 09:05:00', '2026-02-05 09:05:00'),
  (3, 3, 1, 1, TRUE, '2026-02-05 09:10:00', '2026-02-05 09:10:00');

INSERT INTO APPLICATION_MENTOR_APPROVAL (
  approval_id, application_id, mentor_id, decision_status, remarks, decided_at, created_at, updated_at
) VALUES
  (1, 3, 2, 'pending', NULL, NULL, '2026-02-21 11:05:00', '2026-02-21 11:05:00');
