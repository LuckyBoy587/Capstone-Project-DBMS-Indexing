package org.example.internshiptrainingplacement.repository;

import org.example.internshiptrainingplacement.entity.StudentResume;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface StudentResumeRepository extends JpaRepository<StudentResume, Long> {

    default Optional<StudentResume> findByStudentStudentId(Long studentId) {
        return findById(studentId);
    }
}