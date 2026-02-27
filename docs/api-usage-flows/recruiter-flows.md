# Recruiter API Usage Flows

This document outlines the primary API interaction flows for a **Recruiter** user.

---

## Flow 1: Recruiting Dashboard & Filtering

**User Intent:**
Find suitable candidates based on specific criteria (Department, CGPA, Readiness Score).

**Steps:**

1. **METHOD:** `GET /api/recruiter/students`
    **Purpose:** Search and filter the student pool.
    **Auth:** None (Public/Open for Recruiter Portal in this implementation context, or implicitly secured requiring separate auth not shown in basic paths).
    *Note based on implementation: The controller path is `/api/recruiter`. Authentication seems flexible or handled similar to student if a shared Auth service existed, but currently, only `Student` role login was verified in `AuthService`. Assumption: Recruiter access might be internal or pre-authenticated.*

    **Parameters (Query Params):**
    - `department`: Filter by specific dept (e.g., "Computer Science").
    - `minScore`: Minimum Readiness Score (e.g., 75.0).
    - `graduationYear`: Target specific batch (e.g., 2026).
    - `minCgpa`: Minimum academic performance.

    **Data:**
    - **READ:** Queries `STUDENT` and `READINESS_SCORE` tables joined.
    - **COMPUTED:** Filtering logic.
    **End Result:** A paginated list of students (`RecruiterStudentResponse`) matching the criteria.

---

## Flow 2: Application Management

**User Intent:**
Review applications received and update their status (e.g., Shortlist, Reject).

**Dependencies:**

- Student must have applied (See **Student Flow 6**).

**Steps:**

1. **METHOD:** `PATCH /api/recruiter/applications/{id}/status`
    **Purpose:** Change the status of a specific student application.
    **Auth:** Public/Recruiter Context
    **Data:**
    - **READ:** Fetch `APPLICATION` by ID.
    - **STORED:** Update status field (e.g., to `SHORTLISTED`, `INTERVIEW_SCHEDULED`, `REJECTED`).
    **End Result:** The application status is updated, which the student will see next time they fetch their applications.
