package org.example.internshiptrainingplacement.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "placement_drives")
public class PlacementDrive {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long driveId;

    @Column(name = "company_id", insertable = false, updatable = false)
    private Long companyId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "company_id", nullable = false)
    private Company company;

    @Column(name = "created_by_user_id", insertable = false, updatable = false)
    private Long createdByUserId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by_user_id", nullable = false)
    private PlacementCellUser createdBy;

    private String title;
    private String jobRole;
    @Column(length = 2000)
    private String description;
    @Column(length = 2000)
    private String companyExpectations;
    private String location;

    @Enumerated(EnumType.STRING)
    private JobType jobType;
    private String stipendRange;

    private Double minCgpa;
    private Double minReadinessScore;

    private Integer graduationYear;
    private String allowedDepartmentsCsv;
    private String requiredSkills;
    private String requiredSkillsCsv;

    private LocalDateTime applicationDeadline;
    private LocalDateTime driveDate;

    @Enumerated(EnumType.STRING)
    private DriveStatus status = DriveStatus.DRAFT;
    private Boolean isPublished = false;
    private Boolean mentorApprovalRequired = true;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public PlacementDrive() {}

    public Company getCompany() {
        if (company == null && companyId != null) {
            company = new Company();
            company.setCompanyId(companyId);
        }
        return company;
    }

    public void setCompany(Company company) {
        this.company = company;
        if (company != null) {
            this.companyId = company.getCompanyId();
        }
    }

    public PlacementCellUser getCreatedBy() {
        if (createdBy == null && createdByUserId != null) {
            createdBy = new PlacementCellUser();
            createdBy.setPlacementUserId(createdByUserId);
        }
        return createdBy;
    }

    public void setCreatedBy(PlacementCellUser createdBy) {
        this.createdBy = createdBy;
        if (createdBy != null) {
            this.createdByUserId = createdBy.getPlacementUserId();
        }
    }

    public BigDecimal getMinCgpa() {
        return minCgpa == null ? null : BigDecimal.valueOf(minCgpa);
    }

    public void setMinCgpa(BigDecimal val) {
        this.minCgpa = val == null ? null : val.doubleValue();
    }

    public BigDecimal getMinReadinessScore() {
        return minReadinessScore == null ? null : BigDecimal.valueOf(minReadinessScore);
    }

    public void setMinReadinessScore(BigDecimal val) {
        this.minReadinessScore = val == null ? null : val.doubleValue();
    }
}
