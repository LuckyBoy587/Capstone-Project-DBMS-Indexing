# Skill Progress Tracking & Placement Readiness Platform - Capstone Project Documentation

## Project Overview

This is a capstone project for building a **Skill Progress Tracking & Placement Readiness Platform** designed to help students track their technical progress (DSA, coding) and determine their readiness for placement.

**Project Goal:** Create a comprehensive system that monitors student progress on LeetCode, manages skill inventories, calculates placement readiness scores, and facilitates company-student matching for internships and placements.

---

## Project Architecture

### Technology Stack

- **Backend:** Spring Boot 3.3.8 with Spring Security
- **Database:** MySQL 8.x
- **Java Version:** 17
- **Authentication:** JWT (JSON Web Tokens)
- **Build Tool:** Maven
- **Additional Libraries:**
  - Lombok for code generation
  - Spring Data JPA for database operations
  - Spring Security for authentication/authorization
  - JJWT (0.12.6) for JWT token handling

---

## Database Schema

The database (`ITP_DB`) consists of 8 core tables:

### 1. **STUDENT**

- Stores student information (name, email, phone, roll number, department, year, CGPA, etc.)
- Contains password hashes for authentication
- Tracks active status and timestamps
- Unique constraints on email and college roll number
- Indexes for department and graduation year queries

### 2. **LEETCODE_ACCOUNT**

- Links students to their LeetCode profiles
- Stores LeetCode username, profile URL, and verification status
- Caches total problems solved count
- Tracks last sync timestamp for data synchronization
- One-to-one relationship with STUDENT (1 student per account)

### 3. **DAILY_CODING_PROGRESS**

- Records daily LeetCode progress snapshots
- Tracks problems solved (easy, medium, hard)
- Stores contest rating and current streak information
- Date-based unique constraint (one record per student per day)
- Indexes for efficient date range queries

### 4. **STUDENT_SKILL**

- Manages student technical skills (DSA, Web Dev, etc.)
- Proficiency levels: 1-3 (Beginner, Intermediate, Expert)
- Supports skill verification (self-reported vs. verified)
- Tracks skill source (LeetCode, portfolio, etc.)
- Unique constraint on (student_id, skill_name)

### 5. **READINESS_SCORE**

- Calculates placement readiness metrics
- **Components:**
  - Total Score: Overall readiness (0-100)
  - DSA Score: Data Structures & Algorithms proficiency (0-100)
  - Consistency Score: LeetCode activity consistency (0-100)
  - Academic Score: Based on CGPA (0-100)
  - Skill Score: Technical skills assessment (0-100)
- Formula version tracked (v1.1-MVP)
- Indexes on student and timestamp for efficient retrieval

### 6. **COMPANY**

- Stores company/recruiter information
- Minimum hiring requirements:
  - Minimum CGPA required
  - Minimum readiness score
  - Required skills (CSV format)
- Contact information for recruiters
- Website and industry information

### 7. **APPLICATION**

- Student job applications to companies
- **Status states:** applied, shortlisted, interviewed, selected, rejected
- Captures readiness score at time of application
- Unique constraint on (student_id, company_id) to prevent duplicate applications
- Notes field for feedback

### 8. **SEED DATA** (seed.sql)

- Sample students, companies, and applications
- Pre-populated test data for development and testing

---

## Backend Architecture

### Project Structure

```
InternshipTrainingPlacement/
├── src/main/java/org/example/internshiptrainingplacement/
│   ├── entity/              # JPA entities mapping to database tables
│   ├── repository/          # Spring Data JPA repositories for CRUD operations
│   ├── service/             # Business logic layer
│   ├── controller/          # REST API endpoints
│   ├── dto/                 # Data Transfer Objects for API requests/responses
│   ├── security/            # JWT authentication and security configuration
│   ├── exception/           # Custom exceptions and global exception handler
│   └── InternshipTrainingPlacementApplication.java
├── src/main/resources/      # Configuration files
├── pom.xml                  # Maven dependencies
└── target/                  # Compiled output
```

### Core Components

#### **Entities**

- `Student`: Maps to STUDENT table with password hashing
- `LeetCodeAccount`: Represents LeetCode profile connection
- `DailyCodingProgress`: Daily progress snapshots
- `ReadinessScore`: Calculated readiness metrics

#### **Repositories**

- `StudentRepository`: Student data access
- `LeetCodeAccountRepository`: LeetCode account management
- `DailyCodingProgressRepository`: Progress history queries
- `ReadinessScoreRepository`: Readiness score retrieval

#### **Services**

- `AuthService`: User authentication and token generation
- `AuthenticatedStudentService`: JWT-authenticated student operations
- `StudentService`: Student profile and data management
- `ProgressService`: LeetCode progress tracking and synchronization
- `ReadinessService`: Readiness score calculation algorithms

#### **Controllers**

- `AuthController`: Login/authentication endpoints
- `StudentController`: Student profile and progress endpoints
- `RecruiterController`: Recruiter-focused operations (student matching)

#### **Security**

- `SecurityConfig`: Spring Security configuration, endpoint authorization
- `JwtService`: JWT token generation and validation
- `JwtAuthenticationFilter`: Intercepts requests for token verification

#### **Exception Handling**

- `GlobalExceptionHandler`: Centralized exception handling with custom error responses
- `ApiException`, `BadRequestException`, `UnauthorizedException`, `ResourceNotFoundException`
- `ErrorResponse`: Standardized error response format

#### **DTOs (Data Transfer Objects)**

- `AuthLoginRequest/AuthLoginResponse`: Authentication payload
- `StudentProfileResponse`: Student profile details
- `ReadinessScoreResponse`: Readiness metrics response
- `ProgressSyncResponse`: Progress synchronization response
- `RecruiterStudentResponse`: Student data for recruiters
- `StudentBasicDto`: Basic student information

---

## API Endpoints (Implemented)

### Authentication

- **POST /auth/login** - Student/recruiter login with JWT token generation

### Student Endpoints (Protected)

- **GET /api/student/profile** - Retrieve authenticated student profile
- **PUT /api/student/profile** - Update student profile
- **GET /api/student/progress** - Fetch LeetCode progress history
- **POST /api/student/progress/sync** - Manually sync progress with LeetCode

### Recruiter Endpoints (Protected)

- **GET /api/recruiter/students** - List filtered students based on eligibility
- **GET /api/recruiter/students/{id}** - Get specific student details

---

## Development Progress

### Completed Milestones

#### Phase 1: Database Design & Setup ✅

- Designed comprehensive MySQL schema (ITP_DB)
- Implemented 8 core tables with proper relationships and constraints
- Created seed data for testing
- Set up database initialization scripts

#### Phase 2: Backend API Development ✅

- Established Spring Boot project with Maven
- Configured Spring Security with JWT authentication
- Implemented JPA entities and repositories
- Built service layer with business logic
- Created REST controllers with proper routing
- Implemented exception handling framework

#### Phase 3: Authentication & Authorization ✅

- JWT token-based authentication system
- Role-based access control (Student, Recruiter, Admin)
- Secure password hashing
- Protected endpoints with authentication filters

#### Phase 4: Student Progress Tracking ✅

- LeetCode account linking
- Daily progress synchronization
- Progress history storage and retrieval
- Consistency metrics tracking

#### Phase 5: Readiness Scoring ✅

- Multi-component readiness score calculation
  - DSA Score: Based on LeetCode problem-solving
  - Consistency Score: Streak and daily activity
  - Academic Score: CGPA-based calculation
  - Skill Score: Technical skills assessment
- Total score aggregation (v1.1-MVP formula)

#### Phase 6: Company & Application Management ✅

- Company profile management
- Job application tracking
- Student-company matching based on eligibility criteria
- Application status workflow

---

## Key Features

1. **Student Dashboard**
   - View personal profile and progress
   - Track LeetCode metrics (problems solved, streak, rating)
   - Monitor readiness scores
   - Apply to companies

2. **Progress Tracking**
   - Automatic daily sync from LeetCode
   - Historical progress data storage
   - Consistency and streak metrics
   - Difficulty-based problem categorization

3. **Readiness Assessment**
   - Multi-dimensional scoring system
   - Component-based breakdown
   - Real-time score updates
   - Placement eligibility evaluation

4. **Company & Recruiter Portal**
   - Filter students by eligibility criteria
   - View student profiles and scores
   - Track applications
   - Manage job postings

5. **Security**
   - JWT-based stateless authentication
   - Password hashing
   - Role-based authorization
   - Protected API endpoints

---

## Git History

| Commit | Message |
|--------|---------|
| f9b9974 | Refactor coding platform account handling to LeetCodeAccount, update related services and repositories |
| 92ac955 | Add entities, repositories, services, and exception handling for student progress tracking |
| 24cdb52 | Sync all project changes and project structure |
| c994f69 | Add detailed README for Database Query Optimization Prototype |
| ea423f5 | First commit |

---

## Configuration Files

### Spring Boot Configuration

- **application.properties** or **application.yml** - Database connection, server port, JWT secrets
- **Maven POM.xml** - Dependency management and build configuration

### Database

- **base_schema.sql** - Complete database schema DDL
- **base_schema.json** - Schema definition in JSON format
- **seed.sql** - Sample data for development and testing

---

## How to Run the Project

### Prerequisites

1. Java 17 or higher
2. MySQL 8.x server
3. Maven 3.6+

### Setup Steps

1. Create MySQL database from `DB Setup/base_schema.sql`
2. (Optional) Populate test data: `DB Setup/seed.sql`
3. Configure database connection in `application.properties`
4. Build: `mvn clean build`
5. Run: `mvn spring-boot:run`

---

## Next Steps / Future Enhancements

1. **Frontend Development**
   - Student dashboard UI (React/Angular)
   - Recruiter portal interface
   - Real-time notifications

2. **LeetCode API Integration**
   - Automated progress fetching via LeetCode API
   - Real-time synchronization
   - Webhook-based updates

3. **Advanced Scoring**
   - Machine learning-based readiness prediction
   - Skill recommendation engine
   - Placement probability calculation

4. **Additional Features**
   - Interview preparation modules
   - Mock interview scheduling
   - Peer comparison and leaderboards
   - Company analytics dashboard
   - Resume and portfolio management

5. **Testing & Deployment**
   - Unit and integration test coverage
   - CI/CD pipeline setup
   - Docker containerization
   - Cloud deployment (AWS/GCP)

---

## Team & Contributions

This is a capstone project developed as a comprehensive solution for placement readiness tracking and student-company matching.

---

**Last Updated:** February 26, 2026  
**Project Status:** In Active Development - Phase 1 Complete
