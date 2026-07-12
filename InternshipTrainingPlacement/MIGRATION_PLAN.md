# Firestore to PostgreSQL Migration Plan

This document details the complete analysis and planning required to migrate the Internship Training & Placement (ITP) platform's persistence layer from **Google Firestore** to **PostgreSQL** using **Spring Data JPA**.

---

## 1. Firestore Dependency & SDK Analysis

### Obsolete Dependencies to Remove
- `com.google.firebase:firebase-admin` (Maven dependency in `pom.xml`)
- `com.google.api-client:google-api-client` (optional, if only used for firebase authentication setup; however, Google OAuth2 client credentials should remain for student email domain verification)
- Firebase configurations: `firebase.service-account.path` property in `application.properties` and the `serviceAccountKey.json` key file.

### Obsolete Source Code to Delete
- `org.example.internshiptrainingplacement.config.FirestoreConfig` (contains the bean configuration for `Firestore` and the custom sequential `FirestoreIdGenerator`).

### Direct Firestore SDK API References to Remove
All occurrences of the following Google Cloud Firestore APIs inside the repository layer:
- `com.google.cloud.firestore.Firestore`
- `com.google.cloud.firestore.DocumentReference`
- `com.google.cloud.firestore.DocumentSnapshot`
- `com.google.cloud.firestore.QuerySnapshot`
- `com.google.cloud.firestore.QueryDocumentSnapshot`
- `com.google.cloud.firestore.WriteBatch`
- `com.google.cloud.firestore.AggregateQuerySnapshot`
- Firestore annotations: `@PropertyName` and `@Exclude` (located in package `com.google.cloud.firestore.annotation`).

---

## 2. Domain Model & Relational Inference

The Firestore schema was structured around root-level collections and nested subcollections. The table below maps how the NoSQL documents and subcollections translate into a normalized relational model in PostgreSQL:

| Firestore Collection / Subcollection Path | Target Relational Table | Relationship Type | Cascading / Constraints |
| :--- | :--- | :--- | :--- |
| `/classSections/{id}` | `class_sections` | Root Entity | Unique on `(department, section, year)` |
| `/students/{studentId}` | `students` | Many-to-One to `class_sections` | FK: `class_section_id`, Unique `college_roll_no` |
| Nested inside `/students/{studentId}` (1:1) | `student_github_auth` | One-to-One to `students` | Shared Primary Key (`student_id`), Unique `github_id` |
| Nested inside `/students/{studentId}` (1:1) | `student_college_email_auth` | One-to-One to `students` | Shared Primary Key (`student_id`), Unique `college_email` |
| Nested inside `/students/{studentId}` (1:1) | `student_resumes` | One-to-One to `students` | Shared Primary Key (`student_id`) |
| `/students/{studentId}/skills/{skillId}` | `student_skills` | One-to-Many from `students` | FK: `student_id` (cascade delete) |
| `/students/{studentId}/semesters/{recordId}` | `academic_semester_records` | One-to-Many from `students` | FK: `student_id`, Unique `(student_id, semester_no, academic_year)` |
| `/students/.../semesters/.../subjects/{id}` | `academic_subject_records` | One-to-Many from `academic_semester_records` | FK: `semester_record_id`, Unique `(semester_record_id, subject_code)` |
| Nested inside `/subjects/{id}` (1:1) | `academic_mark_entries` | One-to-One to `academic_subject_records` | Shared Primary Key (`subject_record_id`) |
| `/students/.../semesters/.../auditLogs/{id}` | `academic_mark_audit_logs` | One-to-Many from `academic_semester_records` | FK: `semester_record_id`, FK: `subject_record_id` (nullable) |
| `/students/{studentId}/readinessScores/{id}` | `readiness_scores` | One-to-Many from `students` | FK: `student_id` (cascade delete) |
| `/mentors/{mentorId}` | `faculty_mentors` | One-to-One / Many-to-One to `class_sections` | FK: `class_section_id` (unique), Unique `email` |
| `/companies/{companyId}` | `companies` | Root Entity | Unique `company_name` |
| `/placementUsers/{placementUserId}` | `placement_cell_users` | Root Entity | Unique `email` |
| `/placementDrives/{driveId}` | `placement_drives` | Many-to-One to `companies`, `placement_cell_users` | FKs: `company_id`, `created_by_user_id` |
| `/placementDrives/{driveId}/rounds/{roundId}` | `drive_rounds` | One-to-Many from `placement_drives` | FK: `drive_id` (cascade delete) |
| `/leetcodeAccounts/{accountId}` | `leetcode_accounts` | One-to-One to `students` | FK: `student_id` (unique), Shared PK, Unique `leetcode_username` |
| `/leetcodeAccounts/{accountId}/dailyProgress/{id}` | `daily_coding_progress` | Many-to-One to `leetcode_accounts`, `students` | FKs: `account_id`, `student_id`, Unique `(account_id, progress_date)` |
| `/applications/{applicationId}` | `applications` | Many-to-One to `students`, `companies`, `placement_drives`, `drive_rounds` | FKs: `student_id`, `company_id`, `drive_id`, `current_round_id`. Unique `(student_id, drive_id)` |
| Nested inside `/applications/{id}` (1:1) | `application_mentor_approvals` | One-to-One to `applications`, Many-to-One to `faculty_mentors` | Shared PK (`application_id`), FK: `mentor_id` |
| Nested inside `/applications/{id}` (1:1) | `supervisor_feedbacks` | One-to-One to `applications` | Shared PK (`application_id`) |
| `/applications/{id}/roundProgress/{id}` | `application_round_progress` | Many-to-One to `applications`, `drive_rounds` | FKs: `application_id`, `round_id`. Unique `(application_id, round_id)` |

---

## 3. Entity Migration & JPA Design

### Entity Migration Order
To resolve foreign key constraint dependencies, entities must be registered and populated in the database in the following order:
1. `ClassSection`
2. `Company`, `PlacementCellUser`
3. `Student`, `FacultyMentor` (requires `ClassSection` and `PlacementCellUser`)
4. `StudentGithubAuth`, `StudentCollegeEmailAuth`, `StudentResume` (requires `Student`)
5. `LeetCodeAccount` (requires `Student`)
6. `DailyCodingProgress` (requires `LeetCodeAccount`, `Student`)
7. `StudentSkill`, `ReadinessScore`, `AcademicSemesterRecord` (requires `Student`)
8. `AcademicSubjectRecord` (requires `AcademicSemesterRecord`)
9. `AcademicMarkEntry` (requires `AcademicSubjectRecord`)
10. `AcademicMarkAuditLog` (requires `AcademicSemesterRecord`, `AcademicSubjectRecord`)
11. `PlacementDrive` (requires `Company`, `PlacementCellUser`)
12. `DriveRound` (requires `PlacementDrive`)
13. `Application` (requires `Student`, `Company`, `PlacementDrive`, `DriveRound`)
14. `ApplicationMentorApproval`, `SupervisorFeedback` (requires `Application`, `FacultyMentor`)
15. `ApplicationRoundProgress` (requires `Application`, `DriveRound`)

### JPA Mapping Guidelines
- **Primary Key Generation**: Use `@Id` with `@GeneratedValue(strategy = GenerationType.IDENTITY)` for all entities except string-based keys (`ClassSection`) and mapped one-to-one keys (e.g. `StudentResume`).
- **Fetch Types**: Use `FetchType.LAZY` for all `@ManyToOne` and `@OneToOne` associations to avoid loading unnecessary child associations, protecting against the N+1 query problem.
- **Cascade Types**: Use `CascadeType.ALL` and `orphanRemoval = true` for parent-child ownership compositions (e.g., `Student -> StudentResume`, `AcademicSemesterRecord -> AcademicSubjectRecord`).
- **Preserving Backwards Compatibility**: Declare the original scalar ID fields (e.g., `studentId`, `companyId`) using `@Column(name = "...", insertable = false, updatable = false)` next to the proper `@ManyToOne` object association. This allows direct JSON/DTO reading of these fields without breaking existing controller payloads or frontend contracts.

---

## 4. Repository Refactoring

All custom Firestore repositories will be replaced with standard interface-based `JpaRepository` objects. For example, `ApplicationRepository` changes from a class containing manual `Firestore` transaction and pagination logic to a clean interface:

```java
@Repository
public interface ApplicationRepository extends JpaRepository<Application, Long> {
    Page<Application> findByStudentStudentId(Long studentId, Pageable pageable);
    Page<Application> findByPlacementDriveDriveId(Long driveId, Pageable pageable);
    List<Application> findByPlacementDriveDriveIdOrderByAppliedAtDesc(Long driveId);
    Page<Application> findByPlacementDriveDriveIdAndStatus(Long driveId, String status, Pageable pageable);
    boolean existsByStudentStudentIdAndPlacementDriveDriveId(Long studentId, Long driveId);
    Optional<Application> findByApplicationIdAndStudentStudentId(Long applicationId, Long studentId);
    long countByStatus(String status);

    @Modifying
    @Query("UPDATE Application a SET a.status = 'rejected' WHERE a.placementDrive.driveId = :driveId AND a.status = 'pending_mentor_approval'")
    int bulkRejectPendingForDrive(@Param("driveId") Long driveId);
}
```

---

## 5. Configuration Changes

### Maven Dependencies (`pom.xml`)
Remove:
```xml
<dependency>
    <groupId>com.google.firebase</groupId>
    <artifactId>firebase-admin</artifactId>
    <version>9.3.0</version>
</dependency>
```

Add:
```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-data-jpa</artifactId>
</dependency>
<dependency>
    <groupId>org.postgresql</groupId>
    <artifactId>postgresql</artifactId>
    <scope>runtime</scope>
</dependency>
```

### Application Properties (`application.properties`)
```properties
# PostgreSQL DataSource Config
spring.datasource.url=jdbc:postgresql://${DB_HOST:localhost}:${DB_PORT:5432}/${DB_NAME:itp_db}
spring.datasource.username=${DB_USER:postgres}
spring.datasource.password=${DB_PASS:postgres}
spring.datasource.driver-class-name=org.postgresql.Driver

# JPA Configuration
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.format_sql=true
spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.PostgreSQLDialect
```

---

## 6. Risks & Mitigation Strategies

1. **Jackson JSON Infinite Recursion (Circular References)**:
   - **Risk**: Bi-directional relationships (e.g., `Student -> AcademicSemesterRecord -> Student`) cause Jackson to loop infinitely during REST serialization.
   - **Mitigation**: Use `@JsonIgnore` or `@JsonBackReference` / `@JsonManagedReference` on relational helper attributes. Maintain DTO mapping in key entrypoints.

2. **Sequence/Identity Database Seeder Conflict**:
   - **Risk**: The database seeder (`DatabaseSeeder`) attempts to write records with hardcoded IDs (e.g., `admin.setPlacementUserId(1L)`), which can cause conflicts with PostgreSQL's serial sequences during runtime ID generation.
   - **Mitigation**: Implement sequence updates in migration DDL, or write the seeder to reset database tables and set the sequences post-seeding, or allow the database to assign IDs during seeding.

3. **Temporal Mapping Differences**:
   - **Risk**: Firestore lacks natural support for Java 8 `LocalDateTime`/`LocalDate` (handled using custom `java.util.Date` adapters).
   - **Mitigation**: Map `LocalDateTime` fields with standard `@Column(columnDefinition = "TIMESTAMP")` and `LocalDate` with `@Column(columnDefinition = "DATE")`. Relational Hibernate handles conversion seamlessly, allowing clean removal of adapter methods.
