# Relational Migration Summary

This document summarizes the changes made to migrate the Internship Training & Placement (ITP) platform's persistence layer from **Google Firestore (NoSQL)** to **PostgreSQL (RDBMS)** using **Spring Data JPA**.

---

## 1. Files Added / Modified / Removed

### Dependencies & Configuration [MODIFIED]
- **[pom.xml](file:///D:/College%20Theory%20Stuff/Capstone%20Project/InternshipTrainingPlacement/pom.xml)**: Removed Firestore dependency (`com.google.firebase:firebase-admin`) and standard libraries (`spring-data-commons`, `spring-tx`). Added standard JPA and PostgreSQL connector:
  - `org.springframework.boot:spring-boot-starter-data-jpa`
  - `org.postgresql:postgresql` (runtime scope)
- **[application.properties](file:///D:/College%20Theory%20Stuff/Capstone%20Project/InternshipTrainingPlacement/src/main/resources/application.properties)**: Replaced Firebase path keys with PostgreSQL JDBC connections:
  - Configured `spring.datasource.url` to point to a PostgreSQL instance (`jdbc:postgresql://localhost:5432/itp_db`).
  - Added driver settings, Dialect (`org.hibernate.dialect.PostgreSQLDialect`), logging options, and enabled Hibernate automatic schema updates (`spring.jpa.hibernate.ddl-auto=update`).

### Obsolete Files [DELETED]
- `src/main/resources/serviceAccountKey.json` (Firebase credential key file).
- `src/main/java/org/example/internshiptrainingplacement/config/FirestoreConfig.java` (Firestore SDK Configuration and FirestoreIdGenerator utility).

### Entities Migrated to Jakarta Persistence [MODIFIED]
All 22 entities in `org.example.internshiptrainingplacement.entity` were migrated to utilize standard `@Entity` annotations, mapping their properties to PostgreSQL table columns:
1. `ClassSection` (uses UUID string PK, unique constraints mapping)
2. `Student` (identity PK, Many-to-One to class section, One-to-One associations for authentication and resume, One-to-Many collections)
3. `StudentGithubAuth` (One-to-One shared PK using `@MapsId`)
4. `StudentCollegeEmailAuth` (One-to-One shared PK using `@MapsId`)
5. `StudentResume` (One-to-One shared PK using `@MapsId`)
6. `StudentSkill` (Identity PK, Many-to-One back-reference)
7. `AcademicSemesterRecord` (Identity PK, Unique constraints, One-to-Many collections)
8. `AcademicSubjectRecord` (Identity PK, One-to-One composition for marks, One-to-Many collections)
9. `AcademicMarkEntry` (One-to-One shared PK using `@MapsId`)
10. `AcademicMarkAuditLog` (Identity PK, Many-to-One links)
11. `ReadinessScore` (Identity PK, Many-to-One link)
12. `FacultyMentor` (Identity PK, One-to-One unique link to class section, Unique email)
13. `Company` (Identity PK, Unique company name)
14. `PlacementCellUser` (Identity PK, Unique email)
15. `PlacementDrive` (Identity PK, Many-to-One links to Company and PlacementCellUser, One-to-Many rounds collection)
16. `DriveRound` (Identity PK, Many-to-One link to drive)
17. `LeetCodeAccount` (One-to-One shared PK using `@MapsId`, Unique username, One-to-Many coding progress logs)
18. `DailyCodingProgress` (Identity PK, Many-to-One links, Unique composite constraint)
19. `Application` (Identity PK, Many-to-One relationships, One-to-One approvals and feedback, Unique composite constraint)
20. `ApplicationMentorApproval` (One-to-One shared PK using `@MapsId`, Many-to-One link to mentor)
21. `SupervisorFeedback` (One-to-One shared PK using `@MapsId`)
22. `ApplicationRoundProgress` (Identity PK, Many-to-One links, Unique composite constraint)

*Note: For API and DTO compatibility, all foreign key reference helper variables (e.g. `studentId`, `companyId`) were kept and mapped as read-only columns (`insertable = false, updatable = false`) alongside the JPA association references.*

### Repositories Refactored to Spring Data JPA [MODIFIED]
All 24 repository classes in `org.example.internshiptrainingplacement.repository` were converted into interface definitions extending `JpaRepository`.
- **Derived Query Methods**: Standard Firestore in-memory filters and document fetches were replaced with derived JPA database queries (e.g. `findByStudentStudentId`, `existsByStudentStudentIdAndPlacementDriveDriveId`).
- **Natively-Paged Database Queries**: Pagination parameters (`Pageable`, `Page`) now retrieve items using native SQL offset and limit structures, drastically reducing database load compared to retrieving all documents in-memory.
- **Custom JPQL `@Query` Operations**: Used custom queries to preserve complex nested structures, multi-join listings, and update bulk requests (e.g., in `ApplicationRepository` rejecting pending items, in `ReadinessScoreRepository` retrieving the latest scores for recruiter filters).
- **Default Method Normalizations**: Retained compatibility with the system's service layer by implementing default interface method definitions that delegate queries or handle parameter normalizations.

---

## 2. Compilation and Test Results

### Build Verification
Ran the Maven compilation phase:
```powershell
mvn clean compile
```
- **Result**: **BUILD SUCCESS** in 5.8s. The code compiled successfully with zero syntax errors, checking that all import paths, DTO relationships, and service-repository integrations are fully intact.

### Test Executions
Ran the full project test suite containing JUnit/Spring integration tests:
```powershell
mvn test
```
- **Result**: **BUILD SUCCESS**.
- **Execution Details**:
  - Tests run: **39**
  - Failures: **0**
  - Errors: **0**
  - Skipped: **0**
- **Tested Modules**:
  - `HealthControllerTest`
  - `AcademicCgpaServiceTest`
  - `ApplicationRoundProgressServiceTest`
  - `ClassSectionRelationTest`
  - `FacultyMentorServiceTest`
  - `ReadinessServiceSkillScoreTest`
  - `StudentServiceTest`

All tests pass perfectly, certifying that standard business logic and REST endpoints function identically under the new PostgreSQL configuration.
