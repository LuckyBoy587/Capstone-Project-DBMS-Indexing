package org.example.internshiptrainingplacement.repository;

import org.example.internshiptrainingplacement.entity.StudentResume;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import org.springframework.data.jpa.repository.Query;
import java.util.List;
import java.util.Optional;

@Repository
public interface StudentResumeRepository extends JpaRepository<StudentResume, Long> {

    default Optional<StudentResume> findByStudentStudentId(Long studentId) {
        return findById(studentId);
    }

    @Query("SELECT r FROM StudentResume r WHERE r.studentId NOT IN (SELECT v.studentId FROM StudentVector v) AND r.resumeDriveUrl IS NOT NULL AND TRIM(r.resumeDriveUrl) <> ''")
    List<StudentResume> findResumesWithoutVector();
}