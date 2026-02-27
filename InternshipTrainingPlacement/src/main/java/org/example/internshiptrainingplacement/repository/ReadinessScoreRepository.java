package org.example.internshiptrainingplacement.repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.example.internshiptrainingplacement.entity.ReadinessScore;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ReadinessScoreRepository extends JpaRepository<ReadinessScore, Long> {

    Optional<ReadinessScore> findTopByStudentStudentIdOrderByComputedAtDescScoreIdDesc(Long studentId);

    Optional<ReadinessScore> findTopByStudentStudentIdAndComputedAtBetweenOrderByComputedAtDescScoreIdDesc(Long studentId,
                                                                                                           LocalDateTime dayStart,
                                                                                                           LocalDateTime dayEnd);

    List<ReadinessScore> findByStudentStudentIdAndComputedAtBetweenOrderByComputedAtAscScoreIdAsc(Long studentId,
                                                                                                    LocalDateTime from,
                                                                                                    LocalDateTime to);

    @Query("""
            select rs from ReadinessScore rs
            join rs.student s
            where rs.computedAt = (
                select max(rs2.computedAt)
                from ReadinessScore rs2
                where rs2.student.studentId = s.studentId
            )
            and (:department is null or s.department = :department)
            and (:graduationYear is null or s.graduationYear = :graduationYear)
            and (:minCgpa is null or s.cgpa >= :minCgpa)
            and (:minScore is null or rs.totalScore >= :minScore)
            """)
    Page<ReadinessScore> findLatestScoresForRecruiter(@Param("department") String department,
                                                      @Param("minScore") BigDecimal minScore,
                                                      @Param("graduationYear") Integer graduationYear,
                                                      @Param("minCgpa") BigDecimal minCgpa,
                                                      Pageable pageable);
}
