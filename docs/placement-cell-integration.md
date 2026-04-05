# Placement Cell Integration

## 1. Role Overview: Placement Cell

The **Placement Cell** acts as the central orchestrator of the internship and placement ecosystem. Its primary goal is to bridge the gap between students, faculty mentors, and industrial recruiters through a transparent, data-driven platform.

### Key Responsibilities

- **Opportunity Management**: Posting and verifying internship/training roles.
- **Student Matching**: Using readiness scores to surface best-fit candidates.
- **Process Streamlining**: Managing mentor approvals and interview schedules.
- **Analytics & Reporting**: Tracking overall placement health and student progress.
- **Certification**: Verifying supervisor feedback and generating completion certificates.

---

## 2. Interaction Model

### A. Placement Cell & Students

- **Publishing**: Placement Cell posts opportunities with specific criteria (CGPA, Readiness Score, Skills).
- **Filtering**: Students can access a dedicated view of only those opportunities for which they are eligible based on their current PRI and CGPA.
- **Tracking**: Students see their application status (Applied → Mentor Approved → Shortlisted → Selected).

### B. Placement Cell & Faculty Mentors

- **Approval Workflow**: When a student applies, an automated request is sent to their Faculty Mentor.
- **Verification**: Mentors verify academic eligibility and provide internal clearance.
- **Synchronization**: Academic calendars are synced to prevent interview clashes.

### C. Placement Cell & Recruiters

- **Verified Leads**: Recruiters receive access only to "Placement Ready" student profiles (verified by the platform).
- **Feedback Loop**: After training, recruiters log performance feedback which is used for certificate generation.
- **Dashboards**: Real-time visibility into the hiring funnel for both parties.

---

## 3. Data Schema (Additions)

### 3.1 Opportunity

**Table**: `OPPORTUNITY`

| Field | Type | Description |
|-------|------|-------------|
| `opportunity_id` | BIGINT | Primary Key |
| `company_id` | BIGINT | Foreign Key to Company |
| `title` | VARCHAR(100) | Role title (e.g., "Full Stack Intern") |
| `description` | TEXT | Job description and responsibilities |
| `stipend_range` | VARCHAR(50) | Estimated stipend |
| `location` | VARCHAR(100) | Work location or Remote |
| `is_ppo_eligible` | BOOLEAN | Pre-Placement Offer conversion potential |
| `min_cgpa` | DECIMAL(4,2) | Eligibility criterion |
| `min_readiness_score`| DECIMAL(5,2)| Placement Readiness Index (PRI) requirement |
| `required_skills` | TEXT | Mandatory technical competencies |
| `deadline` | DATETIME | Application closing date |
| `status` | VARCHAR(20) | OPEN, CLOSED, DRAFT |

### 3.2 FacultyMentor

**Table**: `FACULTY_MENTOR`

| Field | Type | Description |
|-------|------|-------------|
| `mentor_id` | BIGINT | Primary Key |
| `full_name` | VARCHAR(100) | Name of faculty member |
| `department` | VARCHAR(60) | Associated academic department |
| `email` | VARCHAR(150) | Institutional email |

### 3.3 InterviewSchedule

**Table**: `INTERVIEW_SCHEDULE`

| Field | Type | Description |
|-------|------|-------------|
| `interview_id` | BIGINT | Primary Key |
| `application_id` | BIGINT | Linked application |
| `scheduled_at` | DATETIME | Date and time of interview |
| `duration_mins` | INT | Duration |
| `mode` | VARCHAR(20) | ONLINE, IN_PERSON |
| `meeting_link` | VARCHAR(255) | For online interviews |

### 3.4 SupervisorFeedback

**Table**: `SUPERVISOR_FEEDBACK`

| Field | Type | Description |
|-------|------|-------------|
| `feedback_id` | BIGINT | Primary Key |
| `application_id` | BIGINT | Linked application |
| `technical_rating` | INT | Score (1-5) |
| `soft_skills_rating` | INT | Score (1-5) |
| `comments` | TEXT | Detailed feedback |
| `is_verified` | BOOLEAN | Verified by Placement Cell |

---

## 4. Proposed Endpoints

### 4.1 Placement Cell Management (`/api/v1/placement-cell`)

| Method | Endpoint | Description |
|--------|----------|-------------|
| **POST** | `/opportunities` | Create a new internship opportunity |
| **GET** | `/opportunities` | List all opportunities with filters |
| **GET** | `/applications` | Monitor all applications across the campus |
| **GET** | `/analytics/stats` | Get placement rate, average stipend, top skills |
| **PATCH**| `/applications/{id}/verify` | Final verification of an application for certificate generation |
| **GET** | `/students/{studentId}/academics/aggregate` | Read aggregate academic score summary for analytics/filtering |

### 4.2 Faculty Mentor Workspace (`/api/v1/faculty-mentor`)

| Method | Endpoint | Description |
|--------|----------|-------------|
| **GET** | `/approvals/pending` | List applications awaiting mentor approval |
| **PATCH**| `/approvals/{id}` | Approve or reject a student's internship request |

### 4.3 Interview Scheduling (`/api/v1/interviews`)

| Method | Endpoint | Description |
|--------|----------|-------------|
| **POST** | `/schedule` | Sync and book an interview slot |
| **GET** | `/my-schedule` | View upcoming interviews (Student/Recruiter role) |

### 4.4 Student Workspace (`/api/v1/students/me`)

| Method | Endpoint | Description |
|--------|----------|-------------|
| **GET** | `/eligible-opportunities` | List internship roles where student meets criteria |
| **POST** | `/applications` | Apply for a specific role |
| **GET** | `/applications` | View my application status history |

---

## 5. End-to-End Workflow

1. **Role Posting**: Placement Cell (or Recruiter with Cell's approval) posts an `Opportunity`.
2. **Eligibility Filtering**: Platform highlights the role to students whose **PRI (Readiness Score)** meets the threshold.
3. **Single-Click Apply**: Student applies using their pre-verified profile.
4. **Mentor Gatekeeper**: Application moves to `PENDING_MENTOR_APPROVAL`. Faculty Mentor reviews and approves.
5. **Shortlisting**: Recruiter views approved, high-PRI students and moves them to `SHORTLISTED`.
6. **Interview**: `InterviewSchedule` is created, avoiding clashes with academic timetables.
7. **Selection**: Status updates to `SELECTED`.
8. **Completion**: After training, `SupervisorFeedback` is logged.
9. **Certification**: Placement Cell generates a verified certificate based on feedback and attendance.
