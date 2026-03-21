USE ITP_DB;

CREATE TABLE IF NOT EXISTS APPLICATION_ROUND_PROGRESS (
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