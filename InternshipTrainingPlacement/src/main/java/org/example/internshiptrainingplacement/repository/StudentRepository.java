package org.example.internshiptrainingplacement.repository;

import org.example.internshiptrainingplacement.entity.ClassSection;
import org.example.internshiptrainingplacement.entity.Student;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.Set;

@Repository
public interface StudentRepository extends JpaRepository<Student, Long> {

    List<Student> findByClassSection(ClassSection classSection);

    Optional<Student> findByGithubAuth_EmailAndIsActiveTrue(String email);

    default Optional<Student> findByGithubEmailAndIsActiveTrue(String email) {
        return findByGithubAuth_EmailAndIsActiveTrue(email);
    }

    Optional<Student> findByCollegeEmailAuth_CollegeEmailAndIsActiveTrue(String email);

    default Optional<Student> findByCollegeEmailAndIsActiveTrue(String email) {
        return findByCollegeEmailAuth_CollegeEmailAndIsActiveTrue(email);
    }

    Optional<Student> findByGithubAuth_Email(String email);

    default Optional<Student> findByGithubEmail(String email) {
        return findByGithubAuth_Email(email);
    }

    Optional<Student> findByCollegeEmailAuth_CollegeEmail(String email);

    default Optional<Student> findByCollegeEmail(String email) {
        return findByCollegeEmailAuth_CollegeEmail(email);
    }

    default Optional<Student> findByAnyEmailAndIsActiveTrue(String email) {
        if (email == null) return Optional.empty();
        Optional<Student> student = findByCollegeEmailAndIsActiveTrue(email);
        if (student.isPresent()) return student;
        return findByGithubEmailAndIsActiveTrue(email);
    }

    @Query("SELECT s FROM Student s WHERE s.isActive = true " +
           "AND (COALESCE(:departmentValues, NULL) IS NULL OR UPPER(trim(s.department)) IN :departmentValues) " +
           "AND (:academicYear IS NULL OR s.graduationYear = :academicYear)")
    Page<Student> findStudentsByDepartmentValuesAndAcademicYearQuery(
            @Param("departmentValues") java.util.Collection<String> departmentValues,
            @Param("academicYear") Integer academicYear,
            Pageable pageable);

    default Page<Student> findStudentsByDepartmentValuesAndAcademicYear(
            Set<String> departmentValues,
            Integer academicYear,
            Pageable pageable) {
        java.util.Collection<String> depts = null;
        if (departmentValues != null && !departmentValues.isEmpty()) {
            depts = departmentValues.stream()
                    .filter(java.util.Objects::nonNull)
                    .map(d -> d.trim().toUpperCase())
                    .toList();
        }
        return findStudentsByDepartmentValuesAndAcademicYearQuery(depts, academicYear, pageable);
    }
}