USE ITP_DB;

-- Align component maxima with current exam pattern:
-- CIA1/CIA2 are out of 50, practical and end-semester exams are out of 100.
UPDATE ASSESSMENT_SCHEME
SET
  cia1_max = 50,
  cia2_max = 50,
  practical_max = CASE
    WHEN UPPER(subject_type) = 'THEORY' THEN 0
    ELSE 100
  END,
  final_max = 100
WHERE UPPER(scheme_name) = 'SKCET_DEFAULT_2026';
