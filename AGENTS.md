# Internship Training & Placement (ITP) Platform - Project Context

## Project Overview

The **Internship Training & Placement (ITP) Platform** is a comprehensive system designed to bridge the gap between students, faculty mentors, and industrial recruiters. It focuses on tracking student skill progress, calculating "Placement Readiness," and streamlining the internship application and interview process.

### Architecture

- **Frontend**: React 19 + Vite 6 (Single Page Application).
- **Backend**: Spring Boot 3.3.8 (RESTful API).
- **Database**: MySQL 8.x.
- **Authentication**: JWT-based security with support for GitHub OAuth2 and Google/College Email (@skcet.ac.in) verification.

### Key Features

- **Placement Readiness Index (PRI v1.3)**: A weighted formula calculating readiness based on DSA (Problem Solving, Difficulty Balance, Global Standing, Volume) and Consistency.
- **LeetCode Integration**: Automated and manual syncing of coding progress.
- **Skill Management**: CRUD operations for technical skills with proficiency levels.
- **Application Workflow**: Student applies for specific Opportunity -> Faculty Mentor approves -> Recruiter shortlists/interview/selects.
- **Placement Cell Integration**: Centralized dashboard for company and opportunity management, analytics, and certification.

---

## Building and Running

### Prerequisites

- **Java 17+**
- **Node.js 18+**
- **Maven 3.6+**
- **MySQL 8.x**

### Quick Start (Windows)

Use the root `start-all.bat` script to kill existing processes on ports 5173/8080 and start both services:

```bash
./start-all.bat
```

### Manual Backend Setup

1. **Database**: Create `itp_db` and run `DB Setup/base_schema.sql` followed by `DB Setup/seed.sql`.
2. **Configuration**: Update `InternshipTrainingPlacement/src/main/resources/application.properties` with your MySQL credentials and a 32+ char `app.jwt.secret`.
3. **Run**:

   ```bash
   cd InternshipTrainingPlacement
   ./mvnw spring-boot:run
   ```

### Manual Frontend Setup

1. **Install Dependencies**:

   ```bash
   cd frontend
   npm install
   ```

2. **Run Dev Server**:

   ```bash
   npm run dev
   ```

   *Frontend runs on <http://localhost:5173> (proxied to :8080).*

---

## Development Conventions

### Backend (Java/Spring Boot)

- **Layered Architecture**: `Controller` -> `Service` -> `Repository` -> `Entity`.
- **DTOs**: Use DTOs for all API requests and responses (located in `dto/`).
- **Security**:
  - Endpoints are protected by `JwtAuthenticationFilter`.
  - Roles: `ROLE_STUDENT`, `ROLE_RECRUITER`, `ROLE_FACULTY_MENTOR`, `ROLE_PLACEMENT_CELL`.
- **Error Handling**: Centralized via `GlobalExceptionHandler` using custom `ApiException` subclasses.
- **Coding Style**: Standard Java naming conventions; Lombok is used for boilerplate reduction.

### Frontend (React)

- **Styling**: Vanilla CSS with a centralized design system in `styles/global.css`.
- **API Interaction**: Centralized Axios instance in `api/axios.js` with JWT interceptors.
- **State Management**: React Context (`AuthContext.jsx`) for authentication state.
- **Icons**: Lucide React.
- **Charts**: Recharts for data visualization (Readiness/Progress).

### Testing

- **Backend**: JUnit 5 and Spring Security Test (found in `src/test/java`).
- **HTTP Testing**: Use the `http_request` MCP server or similar tools to test endpoints.

---

## Key Files & Directories

- `InternshipTrainingPlacement/`: Core backend logic.
- `frontend/src/`: Core frontend logic.
- `docs/`: Detailed functional and API documentation.
  - `docs/BACKEND_API_DOCUMENTATION.md`: Full API reference.
  - `docs/placement-cell-integration.md`: Workflow and role definitions.
- `InternshipTrainingPlacement/src/main/java/org/example/internshiptrainingplacement/entity/Opportunity.java`: Management of specific job roles.
- `DB Setup/`: SQL scripts for schema and sample data.
- `start-all.bat`: Orchestration script for local development.

---
