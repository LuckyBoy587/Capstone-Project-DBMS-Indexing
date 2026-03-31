package org.example.internshiptrainingplacement.repository;

import java.util.List;
import java.util.Optional;
import org.example.internshiptrainingplacement.entity.ApplicationRoundProgress;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ApplicationRoundProgressRepository extends JpaRepository<ApplicationRoundProgress, Long> {

    List<ApplicationRoundProgress> findByApplicationApplicationIdOrderByRoundRoundOrderAscRoundRoundIdAsc(Long applicationId);

    Optional<ApplicationRoundProgress> findByApplicationApplicationIdAndRoundRoundId(Long applicationId, Long roundId);

    boolean existsByApplicationApplicationId(Long applicationId);

    Optional<ApplicationRoundProgress> findByApplicationApplicationIdAndRoundRoundOrder(Long applicationId, Integer roundOrder);
}