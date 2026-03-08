# API Endpoints Documentation

## Authentication Endpoints

### Base Path: `/api/auth` or `/api/v1/auth`

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST   | `/login` | Login endpoint to authenticate users with email and password |
| GET    | `/github/callback?code=...` | GitHub OAuth callback endpoint that returns JWT + student summary |

### Demo Login Credentials

| Field | Value |
|-------|-------|
| Email | <alice.johnson@example.com> |
| Password | $2b$12$alice_hash_demo |

---

## Recruiter Endpoints

### Base Path: `/api/recruiter` or `/api/v1/recruiter`

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET    | `/students` | Retrieve list of students available for recruitment with optional filters (department, minScore, graduationYear, minCgpa). Supports pagination. |
| PATCH | `/applications/{id}/status` | Update the status of an application by its ID |

---

## Student Endpoints

### Base Path: `/api/student` or `/api/v1/students/me`

#### Profile & Progress

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/` or `/profile` | Retrieve the current student's profile information |
| GET | `/progress` | Retrieve paginated list of student progress records |
| POST | `/progress/sync` | Synchronize today's progress data |

#### Readiness

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/readiness/compute` | Compute and calculate the student's readiness score |
| GET | `/readiness/latest` | Retrieve the latest readiness score |
| GET | `/readiness/breakdown` | Get a detailed breakdown of readiness factors |
| GET | `/readiness/history` | Get readiness score history with optional date range filter (from, to) |

#### LeetCode & Coding

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/leetcode/status` | Retrieve the student's LeetCode profile status |

#### Applications

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/eligible-opportunities` | Retrieve list of internship roles where student meets criteria |
| GET | `/applications` | Retrieve paginated list of student's applications |
| POST | `/applications` | Create a new application for a specific opportunity |
| GET | `/applications/{id}` | Retrieve details of a specific application by ID |

#### Skills

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/skills` | Retrieve list of all student skills |
| POST | `/skills` | Create a new skill entry |
| PUT | `/skills/{id}` | Update an existing skill by ID |
| DELETE | `/skills/{id}` | Delete a skill by ID |

---

## Placement Cell Endpoints

### Base Path: `/api/v1/placement-cell`

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST   | `/opportunities` | Create a new internship opportunity |
| GET    | `/opportunities` | List all opportunities |
| GET    | `/applications`  | Monitor all applications across the campus |
| GET    | `/analytics/stats` | Get placement rate, average stipend, top skills |
| PATCH  | `/applications/{id}/verify` | Final verification of an application |

---

## Faculty Mentor Endpoints

### Base Path: `/api/v1/faculty-mentor`

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET    | `/approvals/pending` | List applications awaiting mentor approval |
| PATCH  | `/approvals/{id}` | Approve or reject a student's internship request |

---

## Summary

- **Authentication**: 1 endpoint
- **Recruiter**: 2 endpoints
- **Student**: 16 endpoints
- **Placement Cell**: 5 endpoints
- **Faculty Mentor**: 2 endpoints
- **Total**: 25 API endpoints
