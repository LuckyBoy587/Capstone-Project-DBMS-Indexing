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

2. **METHOD:** `GET /api/auth/github/callback?code=...`
    **Purpose:** Complete GitHub OAuth login and obtain the same JWT response format as regular login.
    **Auth:** None (Public)
    **Data:**
    - **READ:** OAuth `code`, GitHub profile (`/user`), and primary email (`/user/emails` when needed).
    - **COMPUTED:** Access token exchange with GitHub, account resolution/linking.
    - **STORED:**
      - Links existing local student by email (`github_id`, `auth_provider='GITHUB'`) when matched.
      - Creates a new student record when no match exists.
    **End Result:** Returns a `token` (JWT) and basic student details (`StudentBasicDto`).

3. **METHOD:** `GET /api/student/profile`
    **Purpose:** Retrieve full profile details to display on the dashboard.
    **Auth:** Bearer Token (Student)
    **Data:**
    - **READ:** Student entity, associated LeetCode account status.
    **End Result:** Displays name, department, CGPA, and coding platform connection status.

---

## Flow 1b: GitHub OAuth Login (Frontend Integration)

**User Intent:**
Authenticate via GitHub without entering email/password; auto-link to existing account or create new student record.

**Frontend Setup (React Example):**

```javascript
// 1. Store your GitHub OAuth App credentials (from github.com/settings/developers)
const GITHUB_CLIENT_ID = "your_client_id";
const BACKEND_URL = "http://localhost:8080";
const REDIRECT_URI = `${BACKEND_URL}/api/auth/github/callback`;

// 2. "Login with GitHub" button click handler
function handleGitHubLogin() {
  const githubAuthURL = new URL("https://github.com/login/oauth/authorize");
  githubAuthURL.searchParams.append("client_id", GITHUB_CLIENT_ID);
  githubAuthURL.searchParams.append("scope", "read:user,user:email");
  githubAuthURL.searchParams.append("redirect_uri", REDIRECT_URI);
  window.location.href = githubAuthURL.toString();
}
```

**OAuth Callback Flow:**

1. **User clicks "Login with GitHub"** → redirects to GitHub authorize URL.
2. **GitHub prompts user to approve access** (read:user, user:email).
3. **GitHub redirects to backend callback** → `GET /api/auth/github/callback?code=xyz123`
4. **Backend exchanges code for token** → exchanges with GitHub, fetches profile, links/creates student, returns JWT.
5. **Frontend receives response** (JSON with `token` + `student`).

**Handle Backend Callback & Store Token (React):**

```javascript
// Callback redirect handler (runs after GitHub redirects back to backend)
// Backend automatically redirects to your app after returning JWT
// Or create a callback component that extracts code and calls backend directly:

async function handleGitHubCallback() {
  const params = new URLSearchParams(window.location.search);
  const code = params.get("code");

  if (!code) {
    console.error("No authorization code from GitHub");
    return;
  }

  try {
    // Call backend to exchange code for JWT
    const response = await fetch(
      `${BACKEND_URL}/api/auth/github/callback?code=${code}`,
      { method: "GET" }
    );

    if (!response.ok) {
      throw new Error(`GitHub login failed: ${response.statusText}`);
    }

    const { token, student } = await response.json();

    // Store token in localStorage (or secure httpOnly cookie if backend supports)
    localStorage.setItem("authToken", token);
    localStorage.setItem("student", JSON.stringify(student));

    // Redirect to dashboard
    window.location.href = "/dashboard";
  } catch (error) {
    console.error("Error during GitHub login:", error);
    // Show error message to user
  }
}

// Call this in useEffect when callback component mounts
useEffect(() => {
  handleGitHubCallback();
}, []);
```

**Use JWT in Subsequent Requests:**

```javascript
// Helper to add auth header
function getAuthHeaders() {
  const token = localStorage.getItem("authToken");
  return {
    "Authorization": `Bearer ${token}`,
    "Content-Type": "application/json"
  };
}

// Example: Fetch student profile
async function fetchStudentProfile() {
  const response = await fetch(
    `${BACKEND_URL}/api/student/profile`,
    { headers: getAuthHeaders() }
  );
  return response.json();
}
```

**Response Format (Same as `/api/auth/login`):**

```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "student": {
    "studentId": 1,
    "fullName": "Alice Johnson",
    "email": "alice.johnson@example.com",
    "department": "Computer Science",
    "yearOfStudy": 3,
    "graduationYear": 2025,
    "cgpa": 3.85
  }
}
```

**Error Handling:**

| Scenario | HTTP Status | Response | Frontend Action |
|----------|-------------|----------|-----------------|
| Missing code param | 400 | `{ "error": "GitHub authorization code is required" }` | Show error: "Please try again" |
| Invalid/expired code | 401 | `{ "error": "GitHub OAuth failed: invalid or expired code" }` | Redirect to login, retry GitHub auth |
| No usable email on GitHub | 400 | `{ "error": "No primary email found on GitHub account" }` | Show error: "Set primary email on GitHub" |
| Backend GitHub creds missing | 401 | `{ "error": "GitHub OAuth is not configured on the server" }` | Contact admin; show degraded message |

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
View current coding stats and manually trigger a sync with the coding platform (LeetCode).

**Steps:**

1. **METHOD:** `GET /api/student/leetcode/status`
    **Purpose:** Check if the account is verified and when it was last synced.
    **Auth:** Bearer Token (Student)
    **Data:**
    - **READ:** `LEETCODE_ACCOUNT` verification status, last sync timestamp.

2. **METHOD:** `POST /api/student/progress/sync`
    **Purpose:** Force a manual sync of coding problems solved (if within the 1-hour rate limit).
    **Auth:** Bearer Token (Student)
    **Data:**
    - **READ:** Calls LeetCode's GraphQL API (`POST https://leetcode.com/graphql`) with the student's linked `leetcodeUsername`.
    - **COMPUTED:**
        - Easy / Medium / Hard cumulative totals from `acSubmissionNum`.
        - `problemsSolvedToday` = `currentTotal − yesterday's cumulative total` (defaults to `0` if no prior record).
        - `currentStreak` computed by walking backwards through `submissionCalendar` (skips today if no entry yet).
        - `contestRating` from `userContestRanking.rating` (defaults to `0` for unrated users).
    - **STORED:** Upserts today's `DAILY_CODING_PROGRESS` record and updates `LEETCODE_ACCOUNT.lastSyncedAt`.
    - **TRIGGERED:** *Implicitly calls Readiness Recalculation.*
    **End Result:** User sees real problem counts, streak, and contest rating fetched live from LeetCode.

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

## Flow 5: Readiness Score Analysis (PRI v1.3)

**User Intent:**
Understand current employability score (Placement Readiness Index) and how it's trending based on coding performance.

**Steps:**

1. **METHOD:** `GET /api/student/readiness/latest`
    **Purpose:** Quick view of the current readiness score (0-100).
    **Auth:** Bearer Token (Student)
    **Data:**
    - **READ:** Most recent `READINESS_SCORE` record.
    **Response:** `ReadinessScoreResponse` (Total Score, Version `v1.3 (PRI)`).

2. **METHOD:** `POST /api/student/readiness/compute`
    **Purpose:** Manually trigger a score recalculation using the PRI formula.
    **Auth:** Bearer Token (Student)
    **Data:**
    - **COMPUTED:** Aggregates PSS, DBS, CSS, SES, and VS from LeetCode data.
    - **STORED:** New `READINESS_SCORE` entry.
    **End Result:** Returns the newly computed score object.

3. **METHOD:** `GET /api/student/readiness/breakdown`
    **Purpose:** View detailed components of the Placement Readiness Index.
    **Auth:** Bearer Token (Student)
    **Frontend Note:** This is the primary endpoint for building "Readiness Dashboard" widgets.

    **Response Structure (`ReadinessBreakdownResponse`):**
    ```json
    {
      "totalScore": 85.50,
      "formulaVersion": "v1.3 (PRI)",
      "dsaScore": 62.10,        // Sum of PSS + DBS + VS
      "consistencyScore": 23.40, // CSS (Consistency)
      "skillScore": 10.00,       // SES (Submission Efficiency)
      "academicScore": 0.00,     // Not used in PRI spec
      "dsaInputs": {
        "easy_count": 100,
        "medium_count": 80,
        "hard_count": 20,
        "pss_weight": "E*1 + M*3 + H*7",
        "dti_tilt": 3.45,
        "volume_total": 200
      },
      "consistencyInputs": {
        "current_streak": 15,
        "longest_streak": 45,
        "active_days_365": 180,
        "active_days_30": 22
      },
      "academicInputs": {        // Mapped to SES in PRI spec
        "total_accepted": 1200,
        "total_submissions": 2000,
        "acceptance_rate": "60.00%",
        "ses_target": "55%"
      },
      "skillInputs": {
        "verified_skill_count": 5,
        "proficiency_breakdown": { "level_3": 2, "level_2": 3 }
      }
    }
    ```

4. **METHOD:** `GET /api/student/readiness/history`
    **Purpose:** View score trend over time (line chart).
    **Auth:** Bearer Token (Student)

---

## Flow 6: Browsing & Applying to Opportunities

**User Intent:**
Discover internship roles for which they are eligible and submit targeted applications.

**Steps:**

1. **METHOD:** `GET /api/student/eligible-opportunities`
    **Purpose:** Discover open internship roles where the student meets the specific requirements (CGPA and Readiness Score).
    **Auth:** Bearer Token (Student)
    **Data:**
    - **READ:** Fetches all `OPPORTUNITY` records with status `OPEN`.
    - **COMPUTED:** Filters roles by comparing the student's current `cgpa` and latest `totalScore` against the opportunity's `min_cgpa` and `min_readiness_score`.
    **End Result:** Returns a list of `OpportunityResponse` objects containing role details (Title, Stipend, Skills, Deadline).

2. **METHOD:** `GET /api/student/applications`
    **Purpose:** View list of past applications and their status to avoid duplicate effort.
    **Auth:** Bearer Token (Student)

3. **METHOD:** `POST /api/student/applications`
    **Purpose:** Apply for a specific internship role (Opportunity).
    **Auth:** Bearer Token (Student)
    **Data:**
    - **READ:** Validates that the `opportunityId` exists and is `OPEN`.
    - **VALIDATED:** Re-verifies eligibility (CGPA/Readiness) server-side.
    - **CHECKED:** Ensures the student hasn't already applied to this *specific* opportunity.
    - **STORED:** Creates an `APPLICATION` record linked to both the `Company` and the specific `Opportunity`.
    **End Result:** Application submitted successfully with status `applied`.

4. **METHOD:** `GET /api/student/applications/{id}`
    **Purpose:** View details of a specific application, including recruiter notes and snapshot of readiness at time of application.
    **Auth:** Bearer Token (Student)

---

## Flow 7: Testing the Real LeetCode Integration (Manual)

**User Intent:**
Verify that `POST /api/student/progress/sync` fetches live data from LeetCode and stores it correctly.

**Prerequisites:**

1. A student account exists in the `STUDENT` table.
2. A corresponding `LEETCODE_ACCOUNT` row exists with:
   - `leetcode_username` = a **real, public** LeetCode username (e.g., `alice_lc`).
   - `is_verified = 1`.
   - `last_synced_at` = `NULL` or more than 1 hour ago (to bypass the manual rate limit).
3. The application is running and can reach `https://leetcode.com` (outbound HTTPS on port 443).

**Test Steps:**

1. **Login**

    ```
    POST /api/auth/login
    Body: { "email": "alice@example.com", "password": "..." }
    ```

    Save the returned `token`.

2. **Check pre-sync LeetCode status**

    ```
    GET /api/student/leetcode/status
    Authorization: Bearer <token>
    ```

    Note the current `lastSyncedAt` and `lastSyncStatus`.

3. **Trigger a manual sync**

    ```
    POST /api/student/progress/sync
    Authorization: Bearer <token>
    Body: (empty)
    ```

    **Expected 200 response fields to validate:**
    - `easySolvedTotal`, `mediumSolvedTotal`, `hardSolvedTotal` — should match the numbers on the LeetCode profile page for that username.
    - `currentStreak` — should reflect consecutive active days on LeetCode (check the profile's streak widget).
    - `contestRating` — should match the contest rating displayed on the profile, or `0` if the user has never entered a contest.
    - `problemsSolvedToday` — should be `0` if this is the first sync (no baseline), or the delta since yesterday's record.
    - `syncedAt` — should be approximately `now()`.

4. **Verify storage**

    ```
    GET /api/student/progress?size=1&sort=progressDate,desc
    Authorization: Bearer <token>
    ```

    The most recent record should reflect the same totals returned in step 3.

5. **Re-check LeetCode status**

    ```
    GET /api/student/leetcode/status
    Authorization: Bearer <token>
    ```

    `lastSyncStatus` should now be `SUCCESS` and `lastSyncedAt` should be updated.

**Testing Error Paths:**

| Scenario | How to trigger | Expected response |
|---|---|---|
| Invalid LeetCode username | Set `leetcode_username` to a non-existent handle in DB | `500` with message containing the username |
| Rate limit hit | Call `POST /api/student/progress/sync` twice within 1 hour | `429 Too Many Requests` |
| Unverified account | Set `is_verified = 0` in DB | `400 Bad Request` |
| LeetCode unreachable (network blocked) | Block outbound HTTPS or use a bad URL in tests | `500` with connectivity error message |
