package org.example.internshiptrainingplacement.repository;

import org.example.internshiptrainingplacement.dto.JobSimilarityProjection;
import org.example.internshiptrainingplacement.entity.JobVector;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface JobVectorRepository extends JpaRepository<JobVector, Long> {

    @Query(value = """
        SELECT 
            pd.drive_id AS driveId,
            pd.title AS title,
            pd.job_role AS jobRole,
            pd.location AS location,
            pd.min_cgpa AS minCgpa,
            pd.min_readiness_score AS minReadinessScore,
            (1.0 - (jv.embedding <=> sv.embedding)) AS similarityScore
        FROM job_vectors jv
        JOIN placement_drives pd ON jv.drive_id = pd.drive_id
        JOIN student_vectors sv ON sv.student_id = :studentId
        WHERE pd.status = 'PUBLISHED'
          AND pd.is_published = true
          AND (pd.min_cgpa IS NULL OR pd.min_cgpa <= :studentCgpa)
        ORDER BY (jv.embedding <=> sv.embedding) ASC
        LIMIT :limit
        """, nativeQuery = true)
    List<JobSimilarityProjection> findTopMatchingJobsForStudent(
            @Param("studentId") Long studentId,
            @Param("studentCgpa") Double studentCgpa,
            @Param("limit") int limit
    );
}
