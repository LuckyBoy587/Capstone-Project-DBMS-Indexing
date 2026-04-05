USE ITP_DB;

-- Academic performance module with scheme-based scoring and auditability.

CREATE TABLE IF NOT EXISTS ASSESSMENT_SCHEME (
  scheme_id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
  scheme_name VARCHAR(80) NOT NULL,
  subject_type VARCHAR(30) NOT NULL,
  cia1_max DECIMAL(5,2) NOT NULL DEFAULT 0,
  cia2_max DECIMAL(5,2) NOT NULL DEFAULT 0,
  practical_max DECIMAL(5,2) NOT NULL DEFAULT 0,
  final_max DECIMAL(5,2) NOT NULL DEFAULT 0,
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

CREATE TABLE IF NOT EXISTS ACADEMIC_SEMESTER_RECORD (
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

CREATE TABLE IF NOT EXISTS ACADEMIC_SUBJECT_RECORD (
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

CREATE TABLE IF NOT EXISTS ACADEMIC_MARK_ENTRY (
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

CREATE TABLE IF NOT EXISTS ACADEMIC_MARK_AUDIT_LOG (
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

INSERT INTO ASSESSMENT_SCHEME (
  scheme_name,
  subject_type,
  cia1_max,
  cia2_max,
  practical_max,
  final_max,
  cia1_weight,
  cia2_weight,
  practical_weight,
  final_weight,
  pass_rules,
  is_active
) VALUES
  ('SKCET_DEFAULT_2026', 'THEORY', 50, 50, 0, 100, 15, 15, 0, 70, 'Pass if final_exam >= 40 and overall >= 50', TRUE),
  ('SKCET_DEFAULT_2026', 'PRACTICAL', 50, 50, 100, 100, 15, 15, 35, 35, 'Pass if practical_exam + final_exam >= 50', TRUE),
  ('SKCET_DEFAULT_2026', 'THEORY_PRACTICAL', 50, 50, 100, 100, 10, 10, 20, 60, 'Pass if final_exam >= 40 and overall >= 50', TRUE)
ON DUPLICATE KEY UPDATE
  cia1_max = VALUES(cia1_max),
  cia2_max = VALUES(cia2_max),
  practical_max = VALUES(practical_max),
  final_max = VALUES(final_max),
  cia1_weight = VALUES(cia1_weight),
  cia2_weight = VALUES(cia2_weight),
  practical_weight = VALUES(practical_weight),
  final_weight = VALUES(final_weight),
  pass_rules = VALUES(pass_rules),
  is_active = VALUES(is_active);
