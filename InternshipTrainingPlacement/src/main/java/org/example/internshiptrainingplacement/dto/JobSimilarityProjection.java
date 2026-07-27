package org.example.internshiptrainingplacement.dto;

public interface JobSimilarityProjection {
    Long getDriveId();
    String getTitle();
    String getJobRole();
    String getLocation();
    Double getMinCgpa();
    Double getMinReadinessScore();
    Double getSimilarityScore();
}
