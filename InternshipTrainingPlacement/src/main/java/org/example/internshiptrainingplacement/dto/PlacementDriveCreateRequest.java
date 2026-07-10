package org.example.internshiptrainingplacement.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.Getter;
import lombok.Setter;
import org.example.internshiptrainingplacement.entity.JobType;

@Getter
@Setter
public class PlacementDriveCreateRequest {

    private Long companyId;

    @NotBlank(message = "Company name is required")
    private String companyName;

    @NotBlank(message = "Title is required")
    private String title;

    private String jobRole;
    private String description;
    private String companyExpectations;
    private String location;
    private JobType jobType;
    private String stipendRange;
    private BigDecimal minCgpa;
    private BigDecimal minReadinessScore;
    private Integer graduationYear;
    private String allowedDepartmentsCsv;
    private String requiredSkills;
    private String requiredSkillsCsv;
    private LocalDateTime applicationDeadline;
    private LocalDateTime driveDate;
    private Boolean mentorApprovalRequired;
}
