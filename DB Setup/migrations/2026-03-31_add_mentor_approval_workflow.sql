-- Migration script for mentor-gated application workflow
-- Date: 2026-03-31

USE ITP_DB;

-- 1) Placement drive-level switch for enabling mentor approval gate
ALTER TABLE PLACEMENT_DRIVE
  ADD COLUMN mentor_approval_required BOOLEAN NOT NULL DEFAULT FALSE AFTER is_published;

UPDATE PLACEMENT_DRIVE
SET mentor_approval_required = TRUE;

-- 2) Application status values now include longer strings (e.g., pending_mentor_approval)
ALTER TABLE APPLICATION
  MODIFY COLUMN status VARCHAR(40) DEFAULT 'APPLIED';

-- 3) Student to mentor assignment table (one active assignment per student)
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

-- 4) Per-application mentor approval decision with remarks and timestamps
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