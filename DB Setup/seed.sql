-- Sample seed data for base_schema.sql (MySQL 8.x)
-- Inserts representative records for every table.

SET NAMES utf8mb4;

-- Make the seed script re-runnable.
SET FOREIGN_KEY_CHECKS = 0;
TRUNCATE TABLE DRIVE_ROUND;
TRUNCATE TABLE PLACEMENT_DRIVE;
TRUNCATE TABLE PLACEMENT_CELL_USER;
TRUNCATE TABLE FACULTY_MENTOR;
TRUNCATE TABLE STUDENT_MENTOR_ASSIGNMENT;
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
  (1, 1, 1, 'Asteria Mega Drive 2026', 'Backend Engineer Intern', 'Build scalable Java backend services.', 'Coimbatore', 'INTERNSHIP', '25k-35k', 7.00, 70.00, 2026, 'Information Technology, Computer Science', 'Java, Spring Boot, SQL', '2026-03-31 23:59:00', 'PUBLISHED', TRUE, TRUE, '2026-02-01 10:00:00'),
  (2, 2, 1, 'NexFin Frontend Hiring', 'Frontend Developer Intern', 'Develop responsive user interfaces with React.', 'Remote', 'INTERNSHIP', '20k-30k', 6.50, 55.00, 2027, 'Computer Science, Information Technology', 'React, JavaScript, CSS', '2026-03-28 23:59:00', 'PUBLISHED', TRUE, TRUE, '2026-02-02 10:15:00'),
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

INSERT INTO ASSESSMENT_SCHEME (
  scheme_id, scheme_name, subject_type,
  cia1_max, cia2_max, practical_max, final_max,
  cia1_weight, cia2_weight, practical_weight, final_weight,
  pass_rules, is_active
) VALUES
  (1, 'SKCET_DEFAULT_2026', 'THEORY', 20.00, 20.00, 0.00, 100.00, 15.00, 15.00, 0.00, 70.00, 'Pass if final_exam >= 40 and overall >= 50', TRUE),
  (2, 'SKCET_DEFAULT_2026', 'PRACTICAL', 20.00, 20.00, 50.00, 50.00, 15.00, 15.00, 35.00, 35.00, 'Pass if practical_exam + final_exam >= 50', TRUE),
  (3, 'SKCET_DEFAULT_2026', 'THEORY_PRACTICAL', 20.00, 20.00, 40.00, 100.00, 10.00, 10.00, 20.00, 60.00, 'Pass if final_exam >= 40 and overall >= 50', TRUE);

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
