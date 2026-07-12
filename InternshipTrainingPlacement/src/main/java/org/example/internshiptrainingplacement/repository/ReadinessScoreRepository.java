package org.example.internshiptrainingplacement.repository;

import org.example.internshiptrainingplacement.entity.ReadinessScore;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface ReadinessScoreRepository extends JpaRepository<ReadinessScore, Long> {

    Optional<ReadinessScore> findTopByStudent_StudentIdOrderByComputedAtDescScoreIdDesc(Long studentId);

    default Optional<ReadinessScore> findTopByStudentStudentIdOrderByComputedAtDescScoreIdDesc(Long studentId) {
        return findTopByStudent_StudentIdOrderByComputedAtDescScoreIdDesc(studentId);
    }

    Optional<ReadinessScore> findTopByStudent_StudentIdAndComputedAtBetweenOrderByComputedAtDescScoreIdDesc(
            Long studentId, LocalDateTime dayStart, LocalDateTime dayEnd);

    default Optional<ReadinessScore> findTopByStudentStudentIdAndComputedAtBetweenOrderByComputedAtDescScoreIdDesc(
            Long studentId, LocalDateTime dayStart, LocalDateTime dayEnd) {
        return findTopByStudent_StudentIdAndComputedAtBetweenOrderByComputedAtDescScoreIdDesc(studentId, dayStart, dayEnd);
    }

    List<ReadinessScore> findByStudent_StudentIdAndComputedAtBetweenOrderByComputedAtAscScoreIdAsc(
            Long studentId, LocalDateTime from, LocalDateTime to);

    default List<ReadinessScore> findByStudentStudentIdAndComputedAtBetweenOrderByComputedAtAscScoreIdAsc(
            Long studentId, LocalDateTime from, LocalDateTime to) {
        return findByStudent_StudentIdAndComputedAtBetweenOrderByComputedAtAscScoreIdAsc(studentId, from, to);
    }

    @Query("SELECT r FROM ReadinessScore r WHERE r.student.isActive = true " +
           "AND (:department IS NULL OR r.student.department = :department) " +
           "AND (:graduationYear IS NULL OR r.student.graduationYear = :graduationYear) " +
           "AND (:minCgpa IS NULL OR r.student.cgpa >= :minCgpa) " +
           "AND (:minScore IS NULL OR r.totalScore >= :minScore) " +
           "AND r.computedAt = (SELECT MAX(r2.computedAt) FROM ReadinessScore r2 WHERE r2.student = r.student)")
    Page<ReadinessScore> findLatestScoresForRecruiterQuery(
            @Param("department") String department,
            @Param("minScore") java.math.BigDecimal minScore,
            @Param("graduationYear") Integer graduationYear,
            @Param("minCgpa") java.math.BigDecimal minCgpa,
            Pageable pageable);

    default Page<ReadinessScore> findLatestScoresForRecruiter(
            String department,
            java.math.BigDecimal minScore,
            Integer graduationYear,
            java.math.BigDecimal minCgpa,
            Pageable pageable) {
        String dept = (department == null || department.trim().isEmpty()) ? null : department.trim();
        return findLatestScoresForRecruiterQuery(dept, minScore, graduationYear, minCgpa, pageable);
    }
}
