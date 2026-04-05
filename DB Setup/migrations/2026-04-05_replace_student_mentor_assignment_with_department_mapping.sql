-- Migration: Replace student_mentor_assignment with mentor department mapping
-- Date: 2026-04-05

USE ITP_DB;

-- Backfill mentor departments from existing active assignments if the table exists.
SET @has_assignment_table := (
  SELECT COUNT(*)
  FROM information_schema.tables
  WHERE table_schema = DATABASE()
    AND table_name = 'STUDENT_MENTOR_ASSIGNMENT'
);

SET @backfill_sql := IF(
  @has_assignment_table > 0,
  'UPDATE FACULTY_MENTOR fm
     LEFT JOIN (
       SELECT sma.mentor_id, MIN(NULLIF(TRIM(s.department), '''')) AS mapped_department
       FROM STUDENT_MENTOR_ASSIGNMENT sma
       JOIN STUDENT s ON s.student_id = sma.student_id
       WHERE sma.is_active = TRUE
       GROUP BY sma.mentor_id
     ) mapping ON mapping.mentor_id = fm.mentor_id
   SET fm.department = COALESCE(NULLIF(TRIM(fm.department), ''''), mapping.mapped_department)',
  'SELECT 1'
);

PREPARE stmt_backfill FROM @backfill_sql;
EXECUTE stmt_backfill;
DEALLOCATE PREPARE stmt_backfill;

-- Normalize student departments to short codes.
UPDATE STUDENT
SET department = CASE UPPER(TRIM(department))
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

-- Normalize mentor departments to short codes.
UPDATE FACULTY_MENTOR
SET department = CASE UPPER(TRIM(department))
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

-- Normalize placement-drive allowed department CSV values to short codes.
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

-- Ensure every mentor has a usable department value.
UPDATE FACULTY_MENTOR
SET department = 'GEN'
WHERE department IS NULL OR TRIM(department) = '';

ALTER TABLE FACULTY_MENTOR
  MODIFY COLUMN department VARCHAR(60) NOT NULL;

DROP TABLE IF EXISTS STUDENT_MENTOR_ASSIGNMENT;
