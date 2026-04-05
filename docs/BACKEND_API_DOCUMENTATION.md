# Backend API Documentation

## Internship Training & Placement Platform

---

## 1. Project Overview

### What is this project?

This is a **Skill Progress Tracking & Placement Readiness Platform** designed to help students track their interview preparation progress and enable recruiters to identify qualified candidates based on their readiness scores.

### Core Features

- **Student Skill Tracking**: Students manage and document their technical skills
- **LeetCode Integration**: Automatic syncing of coding progress from LeetCode
- **Readiness Score Calculation**: The **Placement Readiness Index (PRI v1.3)** formula computes placement readiness based on:
  - **DSA Score (40 pts)**: A composite score derived from:
    - **Problem Solving Score (PSS)**: Weighted difficulty (Hard=7x, Medium=3x, Easy=1x), normalized by 2100.
    - **Difficulty Balance Score (DBS)**: Reward for balanced problem mix using Difficulty Tilt Index (DTI), normalized against a target distribution (100E, 150M, 50H).
    - **Global Standing Score (SES)**: Weighted average of global standing (Beats %): (Easy*0.2 + Medium*0.3 + Hard*0.5).
    - **Volume Score (VS)**: Raw breadth of problem exposure, normalized by 300 problems.
  - **Consistency Score (CSS) (25 pts)**: Based on activity presence, gap punishment, and volume reward.
    - Formula: `Weight * (Presence)^2 * (1 / (1 + AvgGap)) * log(1 + TotalProblems)`
  - **Academic Score**: Currently 0 (Reserved for CGPA integration).
  - **Skill Score**: Currently 0 (Reserved for verified technical skills).
  - **Total PRI**: `DSA Score + Consistency Score` (Max 65 in v1.3).
- **Recruiter Dashboard**: Recruiters can filter and view qualified students
- **Automated Sync**: Nightly automatic syncing of student progress

### Problem Solved

- Provides transparent, measurable readiness metrics for placement
- Automates progress tracking from external platforms (LeetCode)
- Enables data-driven recruitment decisions by recruiters
- Gives students clear visibility into their placement readiness

---

## 2. Tech Stack

| Component | Technology | Version |
|-----------|-----------|---------|
| **Framework** | Spring Boot | 3.3.8 |
| **Java Version** | Java | 17 |
| **Database** | MySQL | Latest (via mysql-connector-j) |
| **Authentication** | JWT + GitHub OAuth2 (callback exchange) | JJWT 0.12.6 + Spring Security OAuth2 Client |
| **Password Encoding** | BCrypt | `BCryptPasswordEncoder` (Direct) or `{bcrypt}` prefix with `DelegatingPasswordEncoder` |
| **ORM** | Hibernate JPA | Spring Data JPA |
| **Validation** | Jakarta Bean Validation | Spring Validation |
| **Caching** | Caffeine Cache | Latest |
| **Dependency Management** | Maven | 3 |
| **Build Tool** | Spring Boot Maven Plugin | Latest |

### Key Dependencies

- `spring-boot-starter-web`: REST API support
- `spring-boot-starter-data-jpa`: Database ORM
- `spring-boot-starter-security`: Authentication & Authorization
- `spring-boot-starter-oauth2-client`: GitHub OAuth2 client configuration
- `jjwt-*`: JWT token generation and parsing
- `lombok`: Code generation (reduces boilerplate)

---

## 3. Project Structure

```
src/main/java/org/example/internshiptrainingplacement/
├── controller/           # REST API endpoints
│   ├── AuthController.java           # Login + Google/GitHub callback endpoints
│   ├── StudentController.java        # Student-specific endpoints (15 routes)
│   ├── RecruiterController.java      # Recruiter-specific endpoints (2 routes)
│   └── PlacementCellController.java  # Staff-specific endpoints
├── service/              # Business logic
│   ├── AuthService.java              # Login + GitHub OAuth exchange + JWT token generation
│   ├── AuthenticatedStudentService.java
│   ├── AuthenticatedRecruiterService.java
│   ├── StudentService.java           # Student profile management
│   ├── StudentSkillService.java      # CRUD for student skills
│   ├── ProgressService.java          # Coding progress tracking
│   ├── ReadinessService.java         # Readiness score computation & retrieval
│   ├── ApplicationService.java       # Internship application management
│   └── SyncSchedulerService.java     # Automated nightly sync scheduler
├── repository/           # Data access layer
│   ├── StudentRepository.java        # Student CRUD
│   ├── StudentSkillRepository.java   # Skill CRUD
│   ├── ReadinessScoreRepository.java # Readiness score persistence
│   ├── DailyCodingProgressRepository.java
│   ├── LeetCodeAccountRepository.java
│   ├── ApplicationRepository.java    # Application CRUD
│   └── CompanyRepository.java        # Company data
├── entity/               # Database models
│   ├── Student.java                  # Student profile
│   ├── StudentSkill.java             # Technical skills
│   ├── LeetCodeAccount.java          # LeetCode profile link
│   ├── DailyCodingProgress.java      # Daily coding metrics
│   ├── ReadinessScore.java           # Computed readiness scores
│   ├── Company.java                  # Internship companies
│   ├── Application.java              # Student applications
│   └── ApplicationStatus.java        # Enum: APPLIED, SHORTLISTED, INTERVIEWED, SELECTED, REJECTED
├── dto/                  # Data Transfer Objects (API request/response)
│   ├── Auth*             # Login request/response
│   ├── auth/GithubUserInfo.java      # GitHub profile DTO
│   ├── Student*          # Student profile & progress DTOs
│   ├── Application*      # Application request/response
│   ├── Readiness*        # Readiness score responses
│   ├── StudentSkill*     # Skill CRUD DTOs
│   ├── ProgressSync*     # Sync response
│   ├── LeetCodeStatus*   # LeetCode status
│   └── RecruiterStudent* # Recruiter view of students
├── security/             # JWT & authentication
│   ├── SecurityConfig.java           # Spring Security configuration
│   ├── JwtService.java               # JWT token generation/validation
│   └── JwtAuthenticationFilter.java  # JWT authentication filter
├── config/               # Application configuration
│   ├── ReadinessFormulaConfig.java   # Readiness formula weights
│   └── CacheConfig.java              # Cache configuration
├── exception/            # Error handling
│   ├── GlobalExceptionHandler.java   # Centralized exception handling
│   ├── ApiException.java
│   ├── BadRequestException.java
│   ├── ConflictException.java
│   ├── ResourceNotFoundException.java
│   ├── UnauthorizedException.java
│   ├── TooManyRequestsException.java
│   └── ErrorResponse.java            # Standard error response format
└── InternshipTrainingPlacementApplication.java  # Spring Boot entry point
```

### Layer Architecture

1. **Controller Layer**: Handles HTTP requests, validates input, calls services
2. **Service Layer**: Contains business logic, orchestrates database operations
3. **Repository Layer**: Database CRUD operations using Spring Data JPA
4. **Entity Layer**: JPA entities representing database tables
5. **Security Layer**: JWT authentication and authorization
6. **Configuration Layer**: Application settings and beans

---

## 4. API Endpoints

### Base URLs

- Student endpoints: `/api/student` or `/api/v1/students/me`
- Recruiter endpoints: `/api/recruiter` or `/api/v1/recruiter`
- Auth endpoints: `/api/auth` or `/api/v1/auth`
- Placement Cell endpoints: `/api/v1/placement-cell` (See [Placement Cell Integration](./placement-cell-integration.md))

---

### 4.0 Academic Performance Endpoints

#### Student (Read-Only)

- **GET** `/api/student/academics` (or `/api/v1/students/me/academics`)
  - Returns semester summaries (published/locked only) and overall academic score.
- **GET** `/api/student/academics/{semester}` (or `/api/v1/students/me/academics/{semester}`)
  - Returns subject-wise mark components and computed totals for a semester.
  - Optional query: `academicYear`.

#### Faculty Mentor (Write + Publish Workflow)

- **GET** `/api/v1/faculty-mentor/students/{studentId}/academics`
  - Returns all semester records for assigned students.
- **POST** `/api/v1/faculty-mentor/students/{studentId}/academics/{semester}`
  - Upserts a draft semester record with subject/component marks.
- **PUT** `/api/v1/faculty-mentor/academic-subject-records/{id}`
  - Updates a single subject record and recomputes semester metrics.
- **PATCH** `/api/v1/faculty-mentor/academics/{semesterRecordId}/publish`
  - Validates and publishes draft record (student-visible).
- **PATCH** `/api/v1/faculty-mentor/academics/{semesterRecordId}/lock`
  - Locks a published record.

#### Placement Cell (Aggregate Read)

- **GET** `/api/v1/placement-cell/students/{studentId}/academics/aggregate`
  - Returns aggregate academic analytics only (latest and overall score, semester score list).
  - Does not expose raw component marks.

---

### 4.1 Authentication Endpoints

#### POST `/api/auth/github/login`

**Description**: Finalize GitHub OAuth login by exchanging authorization code for a JWT token.

**Request Body**:

```json
{
  "code": "8e3c...f1a2"
}
```

| Field | Type | Required | Notes |
|-------|------|----------|-------|
| code | string | Yes | GitHub authorization code |

**Response** (200 OK):

```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "student": {
    "studentId": 1,
    "fullName": "Alice Johnson",
    "personalEmail": "alice@personal.com",
    "department": "Computer Science",
    "yearOfStudy": 3,
    "graduationYear": 2025,
    "cgpa": 3.85,
    "githubUsername": "alice_codes"
  }
}
```

**Status Codes**:

- **200 OK**: Login successful
- **400 Bad Request**: Missing code or GitHub profile error
- **401 Unauthorized**: Invalid or expired code

**Auth Required**: No

---

#### POST `/api/auth/verify-google`

**Description**: Verifies a Google ID Token (from `@skcet.ac.in` account) and returns pre-filled student details.

**Request Body**:

```json
{ "token": "G_ID_TOKEN_HERE" }
```

**Response** (200 OK):

```json
{
  "email": "23euit108@skcet.ac.in",
  "name": "Kowshik",
  "rollNo": "727723euit108",
  "department": "euit",
  "graduationYear": 2027
}
```

---

#### POST `/api/auth/placement-cell/login`

**Description**: Login for Placement Cell staff members.

**Request Body**:

```json
{
  "email": "placement@skcet.ac.in",
  "password": "..."
}
```

**Response** (200 OK):

```json
{
  "token": "...",
  "role": "PLACEMENT_CELL",
  "email": "placement@skcet.ac.in",
  "name": "Placement Cell Admin"
}
```

---

#### POST `/api/auth/faculty-mentor/login`

**Description**: Login for Faculty Mentors.

**Request Body**: Same as above.

**Response** (200 OK):

```json
{
  "token": "...",
  "role": "FACULTY_MENTOR",
  "email": "mentor1@skcet.ac.in",
  "name": "Dr. Priya Raman"
}
```

---

#### POST `/api/auth/github/login` (Replaces Callback)

**Description**: Finalizes login via GitHub. See above.
|-------|------|----------|-------|
| code | string | Yes | OAuth authorization code returned by GitHub |

**Response** (200 OK):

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

**Status Codes**:

- **200 OK**: GitHub login successful
- **400 Bad Request**: Missing code or no usable email on GitHub account
- **401 Unauthorized**: Invalid/expired GitHub code

**Auth Required**: No

---

### 4.2 Student Endpoints

#### GET `/api/student/` or `/api/student/profile`

**Description**: Get the authenticated student's profile.

**Response** (200 OK):

```json
{
  "studentId": 1,
  "fullName": "Alice Johnson",
  "email": "alice.johnson@example.com",
  "phone": "+1-234-567-8900",
  "collegeRollNo": "CS-2021-0042",
  "department": "Computer Science",
  "yearOfStudy": 3,
  "graduationYear": 2025,
  "cgpa": 3.85,
  "codingUsername": "alice_lc",
  "profileUrl": "https://leetcode.com/alice_lc",
  "accountVerified": true,
  "lastSyncedAt": "2025-02-27T02:00:00Z"
}
```

**Status Codes**: 200 OK, 401 Unauthorized

**Auth Required**: Yes (Student role)

---

#### GET `/api/student/progress`

**Description**: Get paginated list of student's daily coding progress.

**Query Parameters**:

| Param | Type | Required | Default | Notes |
|-------|------|----------|---------|-------|
| page | integer | No | 0 | Page number (0-indexed) |
| size | integer | No | 30 | Items per page |
| sort | string | No | - | Sort order (e.g., `progressDate,desc`) |

**Response** (200 OK):

```json
{
  "content": [
    {
      "progressDate": "2025-02-27",
      "problemsSolvedToday": 2,
      "easySolvedTotal": 145,
      "mediumSolvedTotal": 89,
      "hardSolvedTotal": 23,
      "currentStreak": 15,
      "contestRating": 1850
    }
  ],
  "pageable": {
    "pageNumber": 0,
    "pageSize": 30,
    "totalElements": 120,
    "totalPages": 4
  }
}
```

**Status Codes**: 200 OK, 401 Unauthorized

**Auth Required**: Yes (Student role)

---

#### POST `/api/student/progress/sync`

**Description**: Manually sync today's coding progress from LeetCode.

**Request Body**: Empty

**Response** (200 OK):

```json
{
  "progressDate": "2025-02-27",
  "problemsSolvedToday": 2,
  "easySolvedTotal": 145,
  "mediumSolvedTotal": 89,
  "hardSolvedTotal": 23,
  "currentStreak": 15,
  "contestRating": 1850,
  "syncedAt": "2025-02-27T14:30:45Z"
}
```

**Status Codes**: 200 OK, 401 Unauthorized

**Auth Required**: Yes (Student role)

---

#### POST `/api/student/readiness/compute`

**Description**: Compute and calculate the student's readiness score based on current data.

**Request Body**: Empty

**Response** (200 OK):

```json
{
  "scoreId": 1,
  "totalScore": 78.45,
  "dsaScore": 82.00,
  "consistencyScore": 75.50,
  "academicScore": 76.25,
  "skillScore": 70.00,
  "scoreFormulaVersion": "v1.2",
  "computedAt": "2025-02-27T14:30:45Z"
}
```

**Status Codes**: 200 OK, 401 Unauthorized

**Auth Required**: Yes (Student role)

---

#### GET `/api/student/readiness/latest`

**Description**: Get the student's most recent readiness score.

**Response** (200 OK):

```json
{
  "scoreId": 1,
  "totalScore": 78.45,
  "dsaScore": 82.00,
  "consistencyScore": 75.50,
  "academicScore": 76.25,
  "skillScore": 70.00,
  "scoreFormulaVersion": "v1.2",
  "computedAt": "2025-02-27T14:30:45Z"
}
```

**Status Codes**: 200 OK, 401 Unauthorized, 404 Not Found

**Auth Required**: Yes (Student role)

---

#### GET `/api/student/readiness/breakdown`

**Description**: Get a detailed breakdown of all readiness score factors and their calculation inputs.

**Response** (200 OK):

```json
{
  "dsaScore": 82.00,
  "consistencyScore": 75.50,
  "academicScore": 76.25,
  "skillScore": 70.00,
  "totalScore": 78.45,
  "formulaVersion": "v1.2",
  "computedAt": "2025-02-27T14:30:45Z",
  "dsaInputs": {
    "problemsSolved": 257,
    "hardProblems": 23,
    "mediumProblems": 89
  },
  "consistencyInputs": {
    "currentStreak": 15,
    "totalDaysActive": 120
  },
  "academicInputs": {
    "cgpa": 3.85,
    "scaledAcademicScore": 76.25
  },
  "skillInputs": {
    "skillsCount": 12,
    "verifiedSkills": 8,
    "avgProficiency": 2.5
  }
}
```

**Status Codes**: 200 OK, 401 Unauthorized

**Auth Required**: Yes (Student role)

---

#### GET `/api/student/readiness/history`

**Description**: Get readiness score history with optional date range filtering.

**Query Parameters**:

| Param | Type | Required | Format | Notes |
|-------|------|----------|--------|-------|
| from | date | No | YYYY-MM-DD | Start date (inclusive) |
| to | date | No | YYYY-MM-DD | End date (inclusive) |

**Example**: `/api/student/readiness/history?from=2025-01-01&to=2025-02-27`

**Response** (200 OK):

```json
[
  {
    "date": "2025-02-27",
    "totalScore": 78.45,
    "dsaScore": 82.00,
    "consistencyScore": 75.50,
    "academicScore": 76.25,
    "skillScore": 70.00,
    "formulaVersion": "v1.2"
  },
  {
    "date": "2025-02-26",
    "totalScore": 77.80,
    "dsaScore": 81.00,
    "consistencyScore": 74.50,
    "academicScore": 76.25,
    "skillScore": 69.50,
    "formulaVersion": "v1.2"
  }
]
```

**Status Codes**: 200 OK, 401 Unauthorized

**Auth Required**: Yes (Student role)

---

#### GET `/api/student/leetcode/status`

**Description**: Get the student's linked LeetCode account status.

**Response** (200 OK):

```json
{
  "username": "alice_lc",
  "isVerified": true,
  "lastSyncAt": "2025-02-27T02:00:00Z",
  "lastSyncStatus": "SUCCESS"
}
```

**Status Codes**: 200 OK, 401 Unauthorized

**Auth Required**: Yes (Student role)

---

#### GET `/api/student/applications`

**Description**: Get paginated list of student's internship applications.

**Query Parameters**:

| Param | Type | Required | Default |
|-------|------|----------|---------|
| page | integer | No | 0 |
| size | integer | No | 10 |

**Response** (200 OK):

```json
{
  "content": [
    {
      "applicationId": 1,
      "companyId": 5,
      "companyName": "Google",
      "status": "shortlisted",
      "readinessScoreAtApplication": 78.45,
      "appliedAt": "2025-02-20T10:30:00Z",
      "updatedAt": "2025-02-25T15:45:00Z",
      "notes": "Selected for interview round 2"
    }
  ],
  "pageable": {
    "pageNumber": 0,
    "pageSize": 10,
    "totalElements": 5,
    "totalPages": 1
  }
}
```

**Status Codes**: 200 OK, 401 Unauthorized

**Auth Required**: Yes (Student role)

---

#### POST `/api/student/applications`

**Description**: Submit a new application for a specific internship opportunity.

**Request Body**:

```json
{
  "companyId": 5,
  "opportunityId": 12
}
```

| Field | Type | Required | Notes |
|-------|------|----------|-------|
| companyId | integer | Yes | ID of the company |
| opportunityId | integer | Yes | ID of the specific role/opportunity |

**Response** (201 Created):

```json
{
  "applicationId": 10,
  "companyId": 5,
  "companyName": "Google",
  "opportunityId": 12,
  "opportunityTitle": "SDE Intern",
  "status": "applied",
  "readinessScoreAtApplication": 78.45,
  "appliedAt": "2025-02-27T14:30:00Z",
  "updatedAt": "2025-02-27T14:30:00Z",
  "notes": null
}
```

**Status Codes**:

- **201 Created**: Application submitted successfully
- **400 Bad Request**: Missing required IDs or student ineligible (CGPA/Readiness)
- **401 Unauthorized**: Not authenticated
- **409 Conflict**: Already applied to this specific opportunity
- **404 Not Found**: Opportunity or company doesn't exist

**Auth Required**: Yes (Student role)

---

#### POST `/api/student/eligible-drives`

**Description**: Get a list of placement drives where the student meets the minimum eligibility criteria. (Replaces `eligible-opportunities`).

**Response** (200 OK):

```json
[
  {
    "driveId": 12,
    "companyName": "Google",
    "title": "SDE Intern",
    "stipendRange": "30k-50k",
    "location": "Remote",
    "minCgpa": 7.50,
    "minReadinessScore": 65.00,
    "requiredSkillsCsv": "Java, Spring Boot",
    "applicationDeadline": "2025-03-31T23:59:59Z"
  }
]
```

---

**Status Codes**: 200 OK, 401 Unauthorized

**Auth Required**: Yes (Student role)

---

#### GET `/api/student/applications/{id}`

**Description**: Get details of a specific application.

**Path Parameters**:

| Param | Type | Notes |
|-------|------|-------|
| id | integer | Application ID |

**Response** (200 OK):

```json
{
  "applicationId": 1,
  "companyId": 5,
  "companyName": "Google",
  "status": "shortlisted",
  "readinessScoreAtApplication": 78.45,
  "appliedAt": "2025-02-20T10:30:00Z",
  "updatedAt": "2025-02-25T15:45:00Z",
  "notes": "Selected for interview round 2"
}
```

**Status Codes**: 200 OK, 401 Unauthorized, 404 Not Found

**Auth Required**: Yes (Student role)

---

#### GET `/api/student/skills`

**Description**: Get all technical skills for the student.

**Response** (200 OK):

```json
[
  {
    "skillId": 1,
    "skillName": "Java",
    "category": "Programming Language",
    "proficiencyLevel": 3,
    "isVerified": true,
    "source": "leetcode",
    "updatedAt": "2025-02-27T10:00:00Z"
  },
  {
    "skillId": 2,
    "skillName": "System Design",
    "category": "Technical Skill",
    "proficiencyLevel": 2,
    "isVerified": false,
    "source": "manual",
    "updatedAt": "2025-02-20T14:30:00Z"
  }
]
```

**Status Codes**: 200 OK, 401 Unauthorized

**Auth Required**: Yes (Student role)

---

#### POST `/api/student/skills`

**Description**: Add a new technical skill.

**Request Body**:

```json
{
  "skillName": "Docker",
  "category": "DevOps Tools",
  "proficiencyLevel": 2
}
```

| Field | Type | Required | Constraints |
|-------|------|----------|-------------|
| skillName | string | Yes | Max 80 chars |
| category | string | Yes | Max 40 chars |
| proficiencyLevel | integer | Yes | 1-3 (Beginner to Expert) |

**Response** (201 Created):

```json
{
  "skillId": 3,
  "skillName": "Docker",
  "category": "DevOps Tools",
  "proficiencyLevel": 2,
  "isVerified": false,
  "source": "manual",
  "updatedAt": "2025-02-27T14:30:00Z"
}
```

**Status Codes**:

- **201 Created**: Skill added
- **400 Bad Request**: Invalid proficiency level or missing fields
- **401 Unauthorized**: Not authenticated

**Auth Required**: Yes (Student role)

---

#### PUT `/api/student/skills/{id}`

**Description**: Update an existing skill.

**Path Parameters**:

| Param | Type |
|-------|------|
| id | integer |

**Request Body**:

```json
{
  "skillName": "Advanced Docker",
  "category": "DevOps Tools",
  "proficiencyLevel": 3
}
```

**Response** (200 OK):

```json
{
  "skillId": 3,
  "skillName": "Advanced Docker",
  "category": "DevOps Tools",
  "proficiencyLevel": 3,
  "isVerified": false,
  "source": "manual",
  "updatedAt": "2025-02-27T14:45:00Z"
}
```

**Status Codes**: 200 OK, 400 Bad Request, 401 Unauthorized, 404 Not Found

**Auth Required**: Yes (Student role)

---

#### DELETE `/api/student/skills/{id}`

**Description**: Delete a skill.

**Path Parameters**:

| Param | Type |
|-------|------|
| id | integer |

**Response**: 204 No Content (empty body)

**Status Codes**: 204 No Content, 401 Unauthorized, 404 Not Found

**Auth Required**: Yes (Student role)

---

### 4.3 Recruiter Endpoints

#### GET `/api/recruiter/students`

**Description**: Get list of students available for recruitment with optional filtering.

**Query Parameters**:

| Param | Type | Required | Notes |
|-------|------|----------|-------|
| department | string | No | Filter by department (e.g., "Computer Science") |
| minScore | decimal | No | Minimum readiness score (0-100) |
| graduationYear | integer | No | Filter by graduation year |
| minCgpa | decimal | No | Minimum CGPA (0-4.0) |
| page | integer | No | Page number (default: 0) |
| size | integer | No | Items per page (default: 20) |

**Example**: `/api/recruiter/students?department=Computer%20Science&minScore=75&minCgpa=3.5&page=0&size=20`

**Response** (200 OK):

```json
{
  "content": [
    {
      "studentId": 1,
      "fullName": "Alice Johnson",
      "email": "alice.johnson@example.com",
      "department": "Computer Science",
      "yearOfStudy": 3,
      "graduationYear": 2025,
      "cgpa": 3.85,
      "latestTotalScore": 78.45,
      "lastComputedAt": "2025-02-27T14:30:00Z"
    },
    {
      "studentId": 3,
      "fullName": "Bob Smith",
      "email": "bob.smith@example.com",
      "department": "Computer Science",
      "yearOfStudy": 4,
      "graduationYear": 2025,
      "cgpa": 3.65,
      "latestTotalScore": 76.20,
      "lastComputedAt": "2025-02-27T12:00:00Z"
    }
  ],
  "pageable": {
    "pageNumber": 0,
    "pageSize": 20,
    "totalElements": 42,
    "totalPages": 3
  }
}
```

**Status Codes**: 200 OK, 401 Unauthorized

**Auth Required**: Yes (Recruiter role)

---

#### PATCH `/api/recruiter/applications/{id}/status`

**Description**: Update the status of a student application.

**Path Parameters**:

| Param | Type |
|-------|------|
| id | integer | Application ID |

**Request Body**:

```json
{
  "status": "shortlisted",
  "notes": "Selected for technical round. Interview scheduled for March 5."
}
```

| Field | Type | Required | Constraints |
|-------|------|----------|-------------|
| status | string | Yes | One of: applied, shortlisted, interviewed, selected, rejected |
| notes | string | No | Max 2000 chars |

**Response** (200 OK):

```json
{
  "applicationId": 1,
  "companyId": 5,
  "companyName": "Google",
  "status": "shortlisted",
  "readinessScoreAtApplication": 78.45,
  "appliedAt": "2025-02-20T10:30:00Z",
  "updatedAt": "2025-02-27T15:00:00Z",
  "notes": "Selected for technical round. Interview scheduled for March 5."
}
```

**Status Codes**:

- **200 OK**: Status updated
- **400 Bad Request**: Invalid status or notes too long
- **401 Unauthorized**: Not authenticated
- **404 Not Found**: Application doesn't exist

**Auth Required**: Yes (Recruiter role)

---

---

### 4.4 Placement Cell Endpoints

#### GET `/api/v1/placement-cell/dashboard`

**Description**: Get high-level statistics for the placement cell dashboard.

**Response** (200 OK):

```json
{
  "totalDrives": 15,
  "totalApplications": 450,
  "totalSelected": 85,
  "recentDrives": [...]
}
```

---

#### POST `/api/v1/placement-cell/drives`

**Description**: Create a new placement drive.

**Request Body**:

```json
{
  "companyId": 1,
  "title": "SDE Intern 2027",
  "description": "...",
  "stipendRange": "35,000",
  "location": "Bangalore",
  "minCgpa": 8.0,
  "minReadinessScore": 70.0,
  "graduation_year": 2027,
  "required_skills": "Java, React",
  "applicationDeadline": "2026-04-01T10:00:00"
}
```

---

#### GET `/api/v1/placement-cell/drives`

**Description**: List all placement drives. Supports status filtering.

---

#### GET `/api/v1/placement-cell/drives/{id}/applications`

**Description**: Get all applications for a specific drive with optional status filtering.

**Query Params**: `status` (APPLIED, SHORTLISTED, etc.), `page`, `size`.

---

#### PATCH `/api/v1/placement-cell/applications/{id}/status`

**Description**: Update a student's application status from the placement cell side.

**Request Body**:

```json
{
  "status": "SHORTLISTED",
  "notes": "Selected for Round 1"
}
```

---

## 5. Data Models & Entities

### Student

**Table**: `STUDENT`

| Field | Type | Constraints | Purpose |
|-------|------|-------------|---------|
| `student_id` | BIGINT | PK, AUTO_INCREMENT | Unique identifier |
| `full_name` | VARCHAR(100) | NOT NULL | Student's full name |
| `email` | VARCHAR(150) | NOT NULL, UNIQUE | Email for login |
| `github_id` | VARCHAR(50) | UNIQUE, NULL | GitHub account ID for OAuth-linked users |
| `auth_provider` | VARCHAR(20) | NOT NULL, DEFAULT 'LOCAL' | Login method: `LOCAL` or `GITHUB` |
| `phone` | VARCHAR(15) | - | Contact number |
| `college_roll_no` | VARCHAR(20) | NOT NULL, UNIQUE | College registration number |
| `department` | VARCHAR(60) | NOT NULL | Academic department |
| `year_of_study` | INT | NOT NULL | Current year (1-4) |
| `graduation_year` | INT | NOT NULL | Expected graduation year |
| `cgpa` | DECIMAL(4,2) | NOT NULL | Academic GPA (0-4.00) |
| `password_hash` | VARCHAR(255) | NULL | Password hash for LOCAL accounts; NULL for GitHub-only accounts |
| `is_active` | BOOLEAN | NOT NULL | Account status |
| `created_at` | DATETIME | DEFAULT NOW() | Record creation timestamp |
| `updated_at` | DATETIME | DEFAULT NOW() | Last update timestamp |

---

### StudentSkill

**Table**: `STUDENT_SKILL`

| Field | Type | Constraints | Purpose |
|-------|------|-------------|---------|
| `skill_id` | BIGINT | PK, AUTO_INCREMENT | Unique identifier |
| `student_id` | BIGINT | FK, NOT NULL | Reference to Student |
| `skill_name` | VARCHAR(80) | NOT NULL | Name of skill (e.g., "Java", "System Design") |
| `category` | VARCHAR(40) | NOT NULL | Category (e.g., "Programming Language", "DevOps") |
| `proficiency_level` | INT | NOT NULL | 1=Beginner, 2=Intermediate, 3=Expert |
| `is_verified` | BOOLEAN | NOT NULL | If verified by external source |
| `source` | VARCHAR(50) | - | Source of skill ("manual", "leetcode", etc.) |
| `updated_at` | DATETIME | DEFAULT NOW() | Last modification |

---

### LeetCodeAccount

**Table**: `LEETCODE_ACCOUNT`

| Field | Type | Constraints | Purpose |
|-------|------|-------------|---------|
| `account_id` | BIGINT | PK, AUTO_INCREMENT | Unique identifier |
| `student_id` | BIGINT | FK, UNIQUE, NOT NULL | One-to-one with Student |
| `leetcode_username` | VARCHAR(100) | NOT NULL | LeetCode username |
| `profile_url` | VARCHAR(255) | - | LeetCode profile URL |
| `is_verified` | BOOLEAN | NOT NULL | If profile has been verified |
| `total_solved_cache` | INT | - | Cached total problems solved |
| `last_synced_at` | DATETIME | - | Last sync timestamp |
| `created_at` | DATETIME | DEFAULT NOW() | Record creation |

---

### DailyCodingProgress

**Table**: `DAILY_CODING_PROGRESS`

| Field | Type | Constraints | Purpose |
|-------|------|-------------|---------|
| `progress_id` | BIGINT | PK, AUTO_INCREMENT | Unique identifier |
| `account_id` | BIGINT | FK, NOT NULL | Reference to LeetCodeAccount |
| `student_id` | BIGINT | FK, NOT NULL | Reference to Student |
| `progress_date` | DATE | NOT NULL | Date of progress record |
| `problems_solved_today` | INT | NOT NULL | Problems solved on this date |
| `easy_solved_total` | INT | NOT NULL | Cumulative easy problems |
| `medium_solved_total` | INT | NOT NULL | Cumulative medium problems |
| `hard_solved_total` | INT | NOT NULL | Cumulative hard problems |
| `current_streak` | INT | NOT NULL | Consecutive days of activity |
| `contest_rating` | INT | - | LeetCode contest rating |
| `created_at` | DATETIME | DEFAULT NOW() | Record creation |

---

### ReadinessScore

**Table**: `READINESS_SCORE`

| Field | Type | Constraints | Purpose |
|-------|------|-------------|---------|
| `score_id` | BIGINT | PK, AUTO_INCREMENT | Unique identifier |
| `student_id` | BIGINT | FK, NOT NULL | Reference to Student |
| `total_score` | DECIMAL(5,2) | NOT NULL | Overall readiness (0-100) |
| `dsa_score` | DECIMAL(5,2) | NOT NULL | DSA/Coding score component |
| `consistency_score` | DECIMAL(5,2) | NOT NULL | Practice consistency component |
| `academic_score` | DECIMAL(5,2) | NOT NULL | Academic (CGPA) component |
| `skill_score` | DECIMAL(5,2) | NOT NULL | Technical skills component |
| `score_formula_version` | VARCHAR(10) | NOT NULL | Formula version used (e.g., "v1.2") |
| `computed_at` | DATETIME | DEFAULT NOW() | Computation timestamp |

---

### Company

**Table**: `COMPANY`

| Field | Type | Constraints | Purpose |
|-------|------|-------------|---------|
| `company_id` | BIGINT | PK, AUTO_INCREMENT | Unique identifier |
| `company_name` | VARCHAR(100) | NOT NULL | Company name |
| `industry` | VARCHAR(60) | - | Industry segment |
| `website_url` | VARCHAR(255) | - | Company website |
| `recruiter_email` | VARCHAR(150) | - | Recruiter contact email |
| `created_at` | DATETIME | DEFAULT NOW() | Record creation |

---

### Opportunity

**Table**: `OPPORTUNITY`

| Field | Type | Constraints | Purpose |
|-------|------|-------------|---------|
| `opportunity_id` | BIGINT | PK, AUTO_INCREMENT | Unique identifier |
| `company_id` | BIGINT | FK, NOT NULL | Reference to Company |
| `title` | VARCHAR(100) | NOT NULL | Role title |
| `description` | TEXT | - | Job description |
| `stipend_range` | VARCHAR(50) | - | Stipend/Salary info |
| `location` | VARCHAR(100) | - | Office/Remote location |
| `is_ppo_eligible` | BOOLEAN | - | If role can lead to PPO |
| `min_cgpa` | DECIMAL(4,2) | - | Minimum CGPA required |
| `min_readiness_score`| DECIMAL(5,2)| - | Minimum PRI required |
| `required_skills` | TEXT | - | Specific skills for this role |
| `deadline` | DATETIME | - | Application deadline |
| `status` | VARCHAR(20) | DEFAULT 'OPEN' | OPEN, CLOSED, DRAFT |

---

### Application

**Table**: `APPLICATION`

| Field | Type | Constraints | Purpose |
|-------|------|-------------|---------|
| `application_id` | BIGINT | PK, AUTO_INCREMENT | Unique identifier |
| `student_id` | BIGINT | FK, NOT NULL | Reference to Student |
| `company_id` | BIGINT | FK, NOT NULL | Reference to Company |
| `opportunity_id` | BIGINT | FK, NOT NULL | Reference to specific Opportunity |
| `status` | VARCHAR(20) | NOT NULL | Current status (enum values below) |
| `readiness_score_at_apply` | DECIMAL(5,2) | - | Snapshot of readiness at time of application |
| `applied_at` | DATETIME | DEFAULT NOW() | Application submission time |
| `updated_at` | DATETIME | DEFAULT NOW() | Last status update |
| `notes` | TEXT | - | Recruiter notes |

**Status Values**: `applied`, `shortlisted`, `interviewed`, `selected`, `rejected`

---

## 6. Authentication & Security

### Authentication Mechanism: JWT (JSON Web Tokens)

**How it works**:

1. Student authenticates via either `POST /api/auth/login` (email/password) or `GET /api/auth/github/callback` (OAuth code)
2. Backend validates credentials/code and resolves a student account (including LOCAL↔GITHUB linking by email)
3. Backend generates a JWT token
4. Token is returned to frontend and stored (localStorage, sessionStorage, or cookie)
5. Frontend includes token in `Authorization: Bearer <token>` header for subsequent requests
6. JwtAuthenticationFilter validates token on each request
7. If invalid/expired, request returns 401 Unauthorized

### JWT Configuration

- **Algorithm**: HMAC-SHA256
- **Expiration**: 24 hours (86400000 ms) - configurable in `application.properties`
- **Secret Key**: Must be at least 32 characters long (configured in `application.properties`)

### Security Endpoints

| Endpoint | Role Required | Protected |
|----------|---------------|-----------|
| POST `/api/auth/**` | - | No (public) |
| GET/POST `/api/student/**` | STUDENT | Yes |
| GET/PATCH `/api/recruiter/**` | RECRUITER | Yes |
| GET/POST `/api/v1/placement-cell/**` | PLACEMENT_CELL | Yes |
| GET/PATCH `/api/v1/faculty-mentor/**` | FACULTY_MENTOR | Yes |

### GitHub OAuth2 Configuration

Set these values in `application.properties` (using environment variables):

```properties
spring.security.oauth2.client.registration.github.client-id=${GITHUB_CLIENT_ID}
spring.security.oauth2.client.registration.github.client-secret=${GITHUB_CLIENT_SECRET}
spring.security.oauth2.client.registration.github.scope=read:user,user:email
spring.security.oauth2.client.registration.github.redirect-uri={baseUrl}/api/auth/github/callback
```

### Password Security

- Passwords are hashed using **BCrypt** before storage
- Bcrypt includes salt, making rainbow table attacks infeasible
- Password verification is done on login only

### CORS Configuration

- Enabled with default settings (allows cross-origin requests from frontend)
- Configurable in SecurityConfig.java

### Session Management

- **Stateless**: No server-side sessions
- Each request is authenticated independently via JWT token
- Token must be included in Authorization header

---

## 7. Error Handling

### Standard Error Response Format

```json
{
  "timestamp": "2025-02-27T14:30:45Z",
  "status": 400,
  "error": "Bad Request",
  "message": "Validation failed",
  "path": "/api/student/skills",
  "fieldErrors": {
    "skillName": "skillName is required",
    "proficiencyLevel": "proficiencyLevel must be between 1 and 3"
  }
}
```

| Field | Type | Present When |
|-------|------|--------------|
| `timestamp` | DateTime | Always |
| `status` | Integer | Always (HTTP status code) |
| `error` | String | Always (HTTP status reason phrase) |
| `message` | String | Always |
| `path` | String | Always (request URI) |
| `fieldErrors` | Object | Only for validation errors |

### Common HTTP Status Codes

| Code | Meaning | Example Scenario |
|------|---------|------------------|
| **200** | OK | Successful GET, successful status update |
| **201** | Created | New application, new skill created |
| **204** | No Content | Successful DELETE (no response body) |
| **400** | Bad Request | Invalid input data, validation failed |
| **401** | Unauthorized | Missing or invalid JWT token |
| **404** | Not Found | Resource ID doesn't exist |
| **409** | Conflict | Duplicate application, email already exists |
| **429** | Too Many Requests | Rate limit exceeded (if implemented) |
| **500** | Internal Server Error | Unexpected server-side error |

### Exception Types Mapped

| Exception | HTTP Status | Message |
|-----------|-------------|---------|
| `BadRequestException` | 400 | Custom message |
| `UnauthorizedException` | 401 | Custom message |
| `ResourceNotFoundException` | 404 | Custom message |
| `ConflictException` | 409 | Custom message |
| `TooManyRequestsException` | 429 | Custom message |
| Validation Errors | 400 | "Validation failed" + field details |
| Generic Exception | 500 | "Unexpected server error" |

---

## 8. Running the Project Locally

### Prerequisites

- **Java 17** or higher installed
- **Maven 3.6+** installed
- **MySQL Server** running locally (or accessible)
- **Git** (to clone the repo)

### Setup Steps

#### 1. Clone Repository

```bash
git clone <repository-url>
cd InternshipTrainingPlacement
```

#### 2. Create Database

```sql
CREATE DATABASE itp_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

#### 3. Database Schema

Run the DDL scripts in the `DB Setup` folder to create tables:

```bash
mysql -u root -p itp_db < DB\ Setup/schema.sql
```

#### 4. Configure Application Properties

Edit `src/main/resources/application.properties`:

```properties
# Update MySQL credentials
spring.datasource.url=jdbc:mysql://localhost:3306/itp_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC
spring.datasource.username=root
spring.datasource.password=root

# Set a strong JWT secret (minimum 32 characters)
app.jwt.secret=your-very-long-random-secret-key-minimum-32-characters-here

# Port (optional, default is 8080)
server.port=8080
```

#### 5. Build Project

```bash
mvn clean install
```

#### 6. Run Application

```bash
mvn spring-boot:run
```

Or use the JAR:

```bash
mvn clean package
java -jar target/InternshipTrainingPlacement-0.0.1-SNAPSHOT.jar
```

#### 7. Verify It's Running

- API should be available at `http://localhost:8080`
- Test login: `POST http://localhost:8080/api/auth/login`

### Configuration Reference

**Key Properties in `application.properties`**:

```properties
# Database
spring.datasource.url=jdbc:mysql://localhost:3306/itp_db
spring.datasource.username=root
spring.datasource.password=root

# JWT
app.jwt.secret=replace-with-a-very-long-random-secret-key-minimum-32-chars
app.jwt.expiration-ms=86400000  # 24 hours

# Readiness Score Weights
readiness.weight.pss=40.0
readiness.weight.dbs=15.0
readiness.weight.css=25.0
readiness.weight.ses=10.0
readiness.weight.vs=10.0
readiness.formula.version=v1.3 (PRI)

# Scheduled Sync
app.sync.nightly-cron=0 0 2 * * *  # 2:00 AM daily

# Server Port
server.port=8080

# Application Name
spring.application.name=skill-progress-platform
```

### Troubleshooting

- **"Connection refused"**: Ensure MySQL is running
- **"Access denied"**: Check MySQL username/password in properties
- **"Database not found"**: Create the database before running
- **"JWT token validation failed"**: Ensure JWT secret is set and consistent

---

## 9. Phase 2 Status Summary (What's Complete)

### ✅ Completed Features

#### 1. **Authentication System**

- Student login with email/password
- JWT token generation (24-hour expiration)
- Password hashing with BCrypt
- Role-based access control (STUDENT, RECRUITER)
- Request validation and error handling

#### 2. **Student Profile Management**

- View personal profile with academic details
- View and manage technical skills (CRUD operations)
- Link LeetCode account
- View LeetCode profile status

#### 3. **Progress Tracking**

- Automatic daily sync of LeetCode progress (nightly at 2:00 AM)
- Manual progress sync endpoint
- Store and retrieve daily coding metrics:
  - Problems solved per day
  - Difficulty breakdown (Easy/Medium/Hard)
  - Current streak
  - Contest rating

#### 4. **Readiness Score System**

- Compute readiness using the **Placement Readiness Index (PRI v1.3)**:
  - **DSA Score** (Max 40): Composite of PSS, DBS, SES, and VS.
    - **PSS**: `min((E*1 + M*3 + H*7) / 2100, 1.0) * Weight`
    - **DBS**: `min(DTI / DTI_Max, 1.0) * Weight` where `DTI_Max` is ~4.33.
    - **SES**: `(Weighted_Beats / 100) * Weight` where `Weighted_Beats = E_beats*0.2 + M_beats*0.3 + H_beats*0.5`.
    - **VS**: `min(TotalSolved / 300, 1.0) * Weight`
  - **Consistency Score** (Max 25):
    - `(Presence^2) * (1 / (1 + Gap)) * log(1 + Problems) * (25/100)`
  - **Academic Score** (Max 0): Not included in PRI v1.3.
  - **Skill Score** (Max 0): Not included in PRI v1.3.
- Store readiness history for trend tracking
- Retrieve detailed breakdown with input calculations (PSS, DBS, CSS, SES, VS)
- View historical scores with optional date filtering

#### 5. **Internship Applications**

- Students can apply for internship positions
- Application status tracking (applied → shortlisted → interviewed → selected/rejected)
- Snapshot of readiness score at time of application
- Recruiter notes on applications

#### 6. **Recruiter Dashboard**

- View students filtered by:
  - Department
  - Minimum readiness score
  - Minimum CGPA
  - Graduation year
- Pagination support
- Update application statuses with feedback

#### 7. **Data Models**

- 7 core entities fully mapped
- Proper relationships (One-to-One, Many-to-One)
- Timestamping for audit trails
- Enums for application status

#### 8. **API Standards**

- RESTful endpoint design
- Consistent request/response DTOs
- Validation on all inputs
- Comprehensive error handling
- Pagination support

#### 9. **Security**

- JWT-based authentication
- Stateless session management
- CORS configuration
- Role-based authorization

---

### 📊 Current API Status

- **Total Endpoints**: 18
- **Auth Endpoints**: 1
- **Student Endpoints**: 15
- **Recruiter Endpoints**: 2
- **Test Coverage**: Available in `/src/test`

---

### 🚀 What Frontend Can Integrate Now

1. **Authentication Flow**
   - Login page → POST /api/auth/login → Store JWT token
   - Use token in Authorization header for all subsequent requests

2. **Student Dashboard**
   - Display profile info (GET /api/student/profile)
   - Show latest readiness score (GET /api/student/readiness/latest)
   - Display readiness breakdown (GET /api/student/readiness/breakdown)
   - Chart readiness history (GET /api/student/readiness/history)

3. **Coding Progress**
   - Display daily progress metrics (GET /api/student/progress)
   - Show LeetCode connection status (GET /api/student/leetcode/status)
   - Manual sync button (POST /api/student/progress/sync)

4. **Skills Management**
   - List student skills (GET /api/student/skills)
   - Add/edit/delete skills (POST/PUT/DELETE /api/student/skills/{id})

5. **Application Management**
   - Browse companies (need to implement GET /api/companies)
   - Apply for internships (POST /api/student/applications)
   - Track application statuses (GET /api/student/applications)
   - View application details (GET /api/student/applications/{id})

6. **Recruiter Interface**
   - Search qualified students (GET /api/recruiter/students)
   - Update application statuses (PATCH /api/recruiter/applications/{id}/status)

---

### ⚠️ Known Limitations / Future Work

1. **Missing Companies Endpoint**: Endpoint to list available companies not yet exposed via API
2. **LeetCode Integration**: Currently assumes nightly sync; no real API integration with LeetCode
3. **Email Notifications**: No email service implemented for status updates
4. **File Uploads**: No resume/CV upload functionality
5. **Advanced Filtering**: Limited to basic filters; could add more complex queries
6. **Rate Limiting**: Not yet implemented for API endpoints
7. **Audit Logging**: Basic timestamps but no detailed audit trail

---

### 📚 Documentation Artifacts

- This file: `BACKEND_API_DOCUMENTATION.md` - Comprehensive API guide
- `docs/api-contacts.md` - Quick endpoint reference
- `DB Setup/` - Database schemas and initialization scripts

---

## Contact & Support

For questions about the backend API:

- Check the endpoint documentation in Section 4 above
- Review the DTOs and Entity classes for exact field names
- Refer to error responses for validation requirements
- Check application.properties for configuration options

---

**Last Updated**: February 27, 2025  
**Backend Version**: 0.0.1-SNAPSHOT  
**Spring Boot Version**: 3.3.8  
**Status**: Phase 2 Complete ✅
