package org.example.internshiptrainingplacement.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.Getter;
import lombok.Setter;
import org.example.internshiptrainingplacement.entity.DriveStatus;
import org.example.internshiptrainingplacement.entity.JobType;

@Getter
@Setter
public class PlacementDriveResponse {
    private Long driveId;
    private Long companyId;
    private String companyName;
    private String title;
    private String jobRole;
    private String description;
    private String location;
    private JobType jobType;
    private String stipendRange;
    private BigDecimal minCgpa;
    private BigDecimal minReadinessScore;
    private Integer graduationYear;
    private String allowedDepartmentsCsv;
    private String requiredSkillsCsv;
    private LocalDateTime applicationDeadline;
    private LocalDateTime driveDate;
    private DriveStatus status;
    private Boolean isPublished;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
