package org.example.internshiptrainingplacement.repository;

import java.util.Optional;
import org.example.internshiptrainingplacement.entity.Student;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StudentRepository extends JpaRepository<Student, Long> {

    Optional<Student> findByEmailIgnoreCaseAndIsActiveTrue(String email);

    Optional<Student> findByGithubId(String githubId);

    Optional<Student> findByEmail(String email);
}