-- Seed: LG Software Internship Drive [Bangalore]
-- Based on 2027 placement message

-- 1. Insert Company if not exists
INSERT INTO COMPANY (company_name, website_url, industry, created_at)
SELECT 'LG Software', 'https://www.lgsoftindia.com', 'Software Development', NOW()
WHERE NOT EXISTS (
  SELECT 1 FROM COMPANY WHERE company_name = 'LG Software'
);

-- 2. Get the company ID and insert the placement drive
INSERT INTO PLACEMENT_DRIVE (
  company_id,
  created_by_user_id,
  title,
  job_role,
  description,
  company_expectations,
  location,
  job_type,
  stipend_range,
  min_cgpa,
  min_readiness_score,
  graduation_year,
  allowed_departments_csv,
  required_skills_csv,
  application_deadline,
  drive_date,
  status,
  is_published,
  mentor_approval_required,
  created_at,
  updated_at
)
SELECT
  c.company_id,
  NULL, -- No specific creator for seed data
  'LG Software [Bangalore] - Internship hiring',
  'Software Engineer',
  'LG Software is hiring interns for a 8-10 month internship opportunity starting May 2027. Internship stipend: 30,000/month, Full-time CTC: 7.5 LPA',
  '1. Strong understanding of C/C++ programming, data structures, and algorithms.
2. Knowledge of operating systems concepts and memory management.
3. Basic understanding of databases and software development lifecycle (SDLC).
4. Problem-solving mindset with the ability to troubleshoot technical issues.
5. Good communication and teamwork skills.',
  'Bengaluru',
  'INTERNSHIP',
  '30,000/month (Internship), 7.5 LPA (FTE)',
  7.00,
  50.00,
  2027,
  'Computer Science and Engineering, Information Technology, Computer Science (AIML), Computer Science (IoT), Computer Science (Cyber Security), Computer Science and Business Systems',
  'C, C++, Data Structures, Algorithms, Operating Systems, Databases, SDLC, Problem Solving, Communication, Teamwork',
  '2027-03-15 18:00:00', -- Registration deadline: 15th March Sunday 6pm
  '2027-05-01 09:00:00', -- Estimated drive start: May 2027
  'DRAFT',
  false,
  true,
  NOW(),
  NOW()
FROM COMPANY c
WHERE c.company_name = 'LG Software';
