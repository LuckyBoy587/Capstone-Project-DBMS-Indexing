package org.example.internshiptrainingplacement.repository;

import java.util.Optional;
import org.example.internshiptrainingplacement.entity.ReadinessScore;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ReadinessScoreRepository extends JpaRepository<ReadinessScore, Long> {

    Optional<ReadinessScore> findTopByStudentStudentIdOrderByComputedAtDescScoreIdDesc(Long studentId);
}
