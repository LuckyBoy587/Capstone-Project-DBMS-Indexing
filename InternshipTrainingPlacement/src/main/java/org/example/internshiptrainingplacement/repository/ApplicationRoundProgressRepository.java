package org.example.internshiptrainingplacement.repository;

import org.example.internshiptrainingplacement.entity.ApplicationRoundProgress;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ApplicationRoundProgressRepository extends JpaRepository<ApplicationRoundProgress, Long> {

    List<ApplicationRoundProgress> findByApplication_ApplicationIdOrderByRound_RoundOrderAscRound_RoundIdAsc(Long applicationId);

    default List<ApplicationRoundProgress> findByApplicationApplicationIdOrderByRoundRoundOrderAscRoundRoundIdAsc(Long applicationId) {
        return findByApplication_ApplicationIdOrderByRound_RoundOrderAscRound_RoundIdAsc(applicationId);
    }

    Optional<ApplicationRoundProgress> findByApplication_ApplicationIdAndRound_RoundId(Long applicationId, Long roundId);

    default Optional<ApplicationRoundProgress> findByApplicationApplicationIdAndRoundRoundId(Long applicationId, Long roundId) {
        return findByApplication_ApplicationIdAndRound_RoundId(applicationId, roundId);
    }

    boolean existsByApplication_ApplicationId(Long applicationId);

    default boolean existsByApplicationApplicationId(Long applicationId) {
        return existsByApplication_ApplicationId(applicationId);
    }

    Optional<ApplicationRoundProgress> findByApplication_ApplicationIdAndRound_RoundOrder(Long applicationId, Integer roundOrder);

    default Optional<ApplicationRoundProgress> findByApplicationApplicationIdAndRoundRoundOrder(Long applicationId, Integer roundOrder) {
        return findByApplication_ApplicationIdAndRound_RoundOrder(applicationId, roundOrder);
    }

    List<ApplicationRoundProgress> findByRound_RoundId(Long roundId);

    default List<ApplicationRoundProgress> findByRoundRoundId(Long roundId) {
        return findByRound_RoundId(roundId);
    }

    List<ApplicationRoundProgress> findByRound_RoundIdAndStatus(Long roundId, String status);

    default List<ApplicationRoundProgress> findByRoundRoundIdAndStatus(Long roundId, String status) {
        return findByRound_RoundIdAndStatus(roundId, status);
    }

    List<ApplicationRoundProgress> findByApplication_ApplicationIdInAndRound_RoundId(List<Long> applicationIds, Long roundId);

    default List<ApplicationRoundProgress> findByApplicationIdsAndRoundId(List<Long> applicationIds, Long roundId) {
        return findByApplication_ApplicationIdInAndRound_RoundId(applicationIds, roundId);
    }
}