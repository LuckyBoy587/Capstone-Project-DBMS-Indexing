package org.example.internshiptrainingplacement.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "PLACEMENT_DRIVE")
@Getter
@Setter
public class PlacementDrive {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "drive_id")
    private Long driveId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "company_id", nullable = false)
    private Company company;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by_user_id")
    private PlacementCellUser createdBy;

    @Column(name = "title", nullable = false, length = 150)
    private String title;

    @Column(name = "job_role", length = 100)
    private String jobRole;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Column(name = "company_expectations", columnDefinition = "TEXT")
    private String companyExpectations;

    @Column(name = "location", length = 100)
    private String location;

    @Enumerated(EnumType.STRING)
    @Column(name = "job_type", length = 20)
    private JobType jobType;

    @Column(name = "stipend_range", length = 50)
    private String stipendRange;

    @Column(name = "min_cgpa", precision = 4, scale = 2)
    private BigDecimal minCgpa;

    @Column(name = "min_readiness_score", precision = 5, scale = 2)
    private BigDecimal minReadinessScore;

    @Column(name = "graduation_year")
    private Integer graduationYear;

    @Column(name = "allowed_departments_csv", columnDefinition = "TEXT")
    private String allowedDepartmentsCsv;

    @Column(name = "required_skills", length = 500)
    private String requiredSkills;

    @Column(name = "required_skills_csv", columnDefinition = "TEXT")
    private String requiredSkillsCsv;

    @Column(name = "application_deadline")
    private LocalDateTime applicationDeadline;

    @Column(name = "drive_date")
    private LocalDateTime driveDate;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 20)
    private DriveStatus status = DriveStatus.DRAFT;

    @Column(name = "is_published")
    private Boolean isPublished = false;

    @Column(name = "mentor_approval_required", nullable = false)
    private Boolean mentorApprovalRequired = true;

    @Column(name = "created_at", insertable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}
