# Student API Usage Flows

This document outlines the primary API interaction flows for a **Student** user.

---

## Flow 1: Login & Initial Access

**User Intent:**
Authenticate to access the platform and receive a JWT token for subsequent requests.

**Steps:**

1. **METHOD:** `POST /api/auth/login`
    **Purpose:** Submit credentials (email & password) to obtain an access token.
    **Auth:** None (Public)
    **Data:**
    - **READ:** Input `email`, `password`.
    - **COMPUTED:** JWT Token generation, Password hash verification.
    - **STORED:** None (Login audit logs usually, but essentially stateless).
    **End Result:** Returns a `token` (JWT) and basic student details (`StudentBasicDto`). The client must store this token.

2. **METHOD:** `GET /api/student/profile`
    **Purpose:** Retrieve full profile details to display on the dashboard.
    **Auth:** Bearer Token (Student)
    **Data:**
    - **READ:** Student entity, associated LeetCode account status.
    **End Result:** Displays name, department, CGPA, and coding platform connection status.

---

## Flow 2: Platform Linking (Administrative)

**User Intent:**
Connect a visible LeetCode account to the student profile.

**Note:** In the current implementation, account linking is handled administratively or via database seeding. There is no public API endpoint for a student to self-link a new account. The system assumes a `LEETCODE_ACCOUNT` record exists for the student to enable progress tracking.

**Steps:**

- (Manual/Admin DB Entry) -> `LEETCODE_ACCOUNT` table populated.

---

## Flow 3: Progress Tracking & Sync

**User Intent:**
View current coding stats and manually trigger a sync with the coding platform (e.g., LeetCode).

**Steps:**

1. **METHOD:** `GET /api/student/leetcode/status`
    **Purpose:** Check if the account is verified and when it was last synced.
    **Auth:** Bearer Token (Student)
    **Data:**
    - **READ:** `LEETCODE_ACCOUNT` verification status, last sync timestamp.

2. **METHOD:** `POST /api/student/progress/sync`
    **Purpose:** Force a manual sync of coding problems solved (if within rate limits).
    **Auth:** Bearer Token (Student)
    **Data:**
    - **READ:** Fetch latest stats from platform (simulated/fetched).
    - **COMPUTED:** Calculate day's progress (Easy/Medium/Hard counts).
    - **STORED:** Update `DAILY_CODING_PROGRESS` and `LEETCODE_ACCOUNT` timestamps.
    - **TRIGGERED:** *Implicitly calls Readiness Recalculation.*
    **End Result:** User sees updated problem counts and a success message.

3. **METHOD:** `GET /api/student/progress`
    **Purpose:** View historical daily progress (graphs/charts).
    **Auth:** Bearer Token (Student)
    **Data:**
    - **READ:** List of `DAILY_CODING_PROGRESS` records.
    **End Result:** A list of daily activity records (date, problems solved, rating).

---

## Flow 4: Skill Management

**User Intent:**
Add or update verification of technical skills (e.g., Java, React).

**Steps:**

1. **METHOD:** `GET /api/student/skills`
    **Purpose:** List currently claimed skills and their verification status.
    **Auth:** Bearer Token (Student)

2. **METHOD:** `POST /api/student/skills`
    **Purpose:** Add a new skill.
    **Auth:** Bearer Token (Student)
    **Data:**
    - **STORED:** New `STUDENT_SKILL` record.

3. **METHOD:** `PUT /api/student/skills/{id}`
    **Purpose:** Update skill proficiency or status.
    **Auth:** Bearer Token (Student)

---

## Flow 5: Readiness Score Analysis

**User Intent:**
Understand current employability score and how it's trending.

**Steps:**

1. **METHOD:** `GET /api/student/readiness/latest`
    **Purpose:** Quick view of the current readiness score (0-100).
    **Auth:** Bearer Token (Student)
    **Data:**
    - **READ:** Most recent `READINESS_SCORE` record.

2. **METHOD:** `POST /api/student/readiness/compute`
    **Purpose:** (Optional) Manually trigger a score recalculation if the user feels data is stale.
    **Auth:** Bearer Token (Student)
    **Data:**
    - **COMPUTED:** Aggregates weighted scores from DSA, Consistency, Academic, and Skills using the configured formula.
    - **STORED:** New `READINESS_SCORE` entry.
    **End Result:** Returns the newly computed score object.

3. **METHOD:** `GET /api/student/readiness/breakdown`
    **Purpose:** View detailed components (DSA, Consistency, Academic, Skill) of the score.
    **Auth:** Bearer Token (Student)

4. **METHOD:** `GET /api/student/readiness/history`
    **Purpose:** View score trend over time (line chart).
    **Auth:** Bearer Token (Student)

---

## Flow 6: Applying to Companies

**User Intent:**
Browse job openings and submit applications.

**Steps:**

1. **METHOD:** `GET /api/student/applications`
    **Purpose:** View list of past applications and their status.
    **Auth:** Bearer Token (Student)

2. **METHOD:** `POST /api/student/applications`
    **Purpose:** Apply to a specific company/job.
    **Auth:** Bearer Token (Student)
    **Data:**
    - **READ:** Validate eligibility (CGPA, Readiness Score).
    - **STORED:** Create `APPLICATION` record with status `APPLIED`.
    **End Result:** Application submitted successfully.

3. **METHOD:** `GET /api/student/applications/{id}`
    **Purpose:** View details of a specific application.
    **Auth:** Bearer Token (Student)
