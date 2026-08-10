package org.example.internshiptrainingplacement.repository;

import org.example.internshiptrainingplacement.entity.StudentJobRecommendation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface StudentJobRecommendationRepository extends JpaRepository<StudentJobRecommendation, Long> {
    List<StudentJobRecommendation> findByStudentStudentIdOrderByOverallFitScoreDesc(Long studentId);
    Optional<StudentJobRecommendation> findByStudentStudentIdAndDriveDriveId(Long studentId, Long driveId);
}
