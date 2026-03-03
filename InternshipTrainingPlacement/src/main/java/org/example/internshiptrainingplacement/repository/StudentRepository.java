package org.example.internshiptrainingplacement.repository;

import java.util.Optional;
import org.example.internshiptrainingplacement.entity.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface StudentRepository extends JpaRepository<Student, Long> {

    @Query("SELECT s FROM Student s " +
           "JOIN StudentGithubAuth ga ON s.studentId = ga.studentId " +
           "WHERE ga.email = :email AND s.isActive = true")
    Optional<Student> findByEmailIgnoreCaseAndIsActiveTrue(@Param("email") String email);

    @Query("SELECT s FROM Student s " +
           "JOIN StudentGithubAuth ga ON s.studentId = ga.studentId " +
           "WHERE ga.email = :email")
    Optional<Student> findByEmail(@Param("email") String email);

    @Query("SELECT s FROM Student s " +
           "JOIN StudentGithubAuth ga ON s.studentId = ga.studentId " +
           "WHERE ga.email = :email")
    Optional<Student> findByPersonalEmail(@Param("email") String email);
}