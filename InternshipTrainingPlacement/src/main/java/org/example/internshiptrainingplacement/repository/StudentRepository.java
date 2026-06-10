package org.example.internshiptrainingplacement.repository;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.example.internshiptrainingplacement.entity.ClassSection;
import org.example.internshiptrainingplacement.entity.Student;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface StudentRepository extends JpaRepository<Student, Long> {

    List<Student> findByClassSection(ClassSection classSection);


    @Query("SELECT s FROM Student s " +
           "JOIN StudentGithubAuth ga ON s.studentId = ga.studentId " +
           "WHERE ga.email = :email AND s.isActive = true")
    Optional<Student> findByGithubEmailAndIsActiveTrue(@Param("email") String email);

    @Query("SELECT s FROM Student s " +
           "JOIN StudentCollegeEmailAuth ca ON s.studentId = ca.studentId " +
           "WHERE ca.collegeEmail = :email AND s.isActive = true")
    Optional<Student> findByCollegeEmailAndIsActiveTrue(@Param("email") String email);

    @Query("SELECT s FROM Student s " +
           "JOIN StudentGithubAuth ga ON s.studentId = ga.studentId " +
           "WHERE ga.email = :email")
    Optional<Student> findByGithubEmail(@Param("email") String email);

    @Query("SELECT s FROM Student s " +
           "JOIN StudentCollegeEmailAuth ca ON s.studentId = ca.studentId " +
           "WHERE ca.collegeEmail = :email")
    Optional<Student> findByCollegeEmail(@Param("email") String email);

    /**
     * Finds a student by email from either GitHub auth or College Email auth.
     * Tries both auth tables and returns the first match.
     */
    @Query("SELECT s FROM Student s " +
           "LEFT JOIN StudentGithubAuth ga ON s.studentId = ga.studentId " +
           "LEFT JOIN StudentCollegeEmailAuth ca ON s.studentId = ca.studentId " +
           "WHERE (ga.email = :email OR ca.collegeEmail = :email) AND s.isActive = true")
    Optional<Student> findByAnyEmailAndIsActiveTrue(@Param("email") String email);

    @Query("SELECT s FROM Student s " +
           "WHERE s.isActive = true " +
           "AND s.department IS NOT NULL " +
           "AND UPPER(TRIM(s.department)) IN :departmentValues " +
           "AND (:academicYear IS NULL OR s.graduationYear = :academicYear)")
    Page<Student> findStudentsByDepartmentValuesAndAcademicYear(@Param("departmentValues") Set<String> departmentValues,
                                                                @Param("academicYear") Integer academicYear,
                                                                Pageable pageable);
}