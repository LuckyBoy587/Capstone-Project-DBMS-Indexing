package org.example.internshiptrainingplacement.repository;

import java.util.List;
import java.util.Optional;
import org.example.internshiptrainingplacement.entity.ApplicationRoundProgress;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ApplicationRoundProgressRepository extends JpaRepository<ApplicationRoundProgress, Long> {

    List<ApplicationRoundProgress> findByApplicationApplicationIdOrderByRoundRoundOrderAscRoundRoundIdAsc(Long applicationId);

    Optional<ApplicationRoundProgress> findByApplicationApplicationIdAndRoundRoundId(Long applicationId, Long roundId);

    boolean existsByApplicationApplicationId(Long applicationId);

    Optional<ApplicationRoundProgress> findByApplicationApplicationIdAndRoundRoundOrder(Long applicationId, Integer roundOrder);

    List<ApplicationRoundProgress> findByRoundRoundId(Long roundId);

    List<ApplicationRoundProgress> findByRoundRoundIdAndStatus(Long roundId, String status);

    @Query("SELECT p FROM ApplicationRoundProgress p WHERE p.application.applicationId IN :applicationIds AND p.round.roundId = :roundId")
    List<ApplicationRoundProgress> findByApplicationIdsAndRoundId(@Param("applicationIds") List<Long> applicationIds, @Param("roundId") Long roundId);
}