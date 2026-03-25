package org.example.internshiptrainingplacement.repository;

import java.util.Optional;
import org.example.internshiptrainingplacement.entity.StudentResume;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StudentResumeRepository extends JpaRepository<StudentResume, Long> {

    Optional<StudentResume> findByStudentStudentId(Long studentId);
}