USE ITP_DB;

-- Add current_round_id to APPLICATION for quick filtering
ALTER TABLE APPLICATION
  ADD COLUMN current_round_id INT UNSIGNED NULL AFTER notes,
  ADD CONSTRAINT fk_application_current_round
    FOREIGN KEY (current_round_id) REFERENCES DRIVE_ROUND(round_id) ON DELETE SET NULL;

-- Add missing index on APPLICATION(student_id) for student-scoped queries
CREATE INDEX idx_application_student ON APPLICATION(student_id);

-- Add composite index on DRIVE_ROUND(drive_id, round_order) for next-round lookups
CREATE INDEX idx_round_drive_order ON DRIVE_ROUND(drive_id, round_order);

-- Widen APPLICATION_ROUND_PROGRESS.status to accommodate new statuses (pending, shortlisted, failed, skipped)
ALTER TABLE APPLICATION_ROUND_PROGRESS
  MODIFY COLUMN status VARCHAR(30) NOT NULL DEFAULT 'in_review';
