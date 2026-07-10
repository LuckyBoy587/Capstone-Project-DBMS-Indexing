package org.example.internshiptrainingplacement.entity;

import com.google.cloud.firestore.annotation.Exclude;
import com.google.cloud.firestore.annotation.PropertyName;
import lombok.Getter;
import lombok.Setter;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
public class PlacementDrive {

    private Long driveId;

    private Long companyId;
    @Exclude
    private Company company; // reference helper

    private Long createdByUserId;
    @Exclude
    private PlacementCellUser createdBy; // reference helper

    private String title;
    private String jobRole;
    private String description;
    private String companyExpectations;
    private String location;

    private JobType jobType;
    private String stipendRange;

    private Double minCgpa;
    private Double minReadinessScore;

    private Integer graduationYear;
    private String allowedDepartmentsCsv;
    private String requiredSkills;
    private String requiredSkillsCsv;

    @Exclude
    private LocalDateTime applicationDeadline;
    @Exclude
    private LocalDateTime driveDate;

    private DriveStatus status = DriveStatus.DRAFT;
    private Boolean isPublished = false;
    private Boolean mentorApprovalRequired = true;

    @Exclude
    private LocalDateTime createdAt;
    @Exclude
    private LocalDateTime updatedAt;

    public PlacementDrive() {}

    @Exclude
    public Company getCompany() {
        if (company == null && companyId != null) {
            company = new Company();
            company.setCompanyId(companyId);
        }
        return company;
    }

    @Exclude
    public void setCompany(Company company) {
        this.company = company;
        if (company != null) {
            this.companyId = company.getCompanyId();
        }
    }

    @Exclude
    public PlacementCellUser getCreatedBy() {
        if (createdBy == null && createdByUserId != null) {
            createdBy = new PlacementCellUser();
            createdBy.setPlacementUserId(createdByUserId);
        }
        return createdBy;
    }

    @Exclude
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

    @Exclude
    public LocalDateTime getApplicationDeadline() {
        return applicationDeadline;
    }

    @Exclude
    public void setApplicationDeadline(LocalDateTime applicationDeadline) {
        this.applicationDeadline = applicationDeadline;
    }

    @Exclude
    public LocalDateTime getDriveDate() {
        return driveDate;
    }

    @Exclude
    public void setDriveDate(LocalDateTime driveDate) {
        this.driveDate = driveDate;
    }

    @Exclude
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    @Exclude
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    @Exclude
    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    @Exclude
    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    @PropertyName("applicationDeadline")
    public java.util.Date getApplicationDeadlineDate() {
        return applicationDeadline == null ? null : java.sql.Timestamp.valueOf(applicationDeadline);
    }

    @PropertyName("applicationDeadline")
    public void setApplicationDeadlineDate(java.util.Date date) {
        this.applicationDeadline = date == null ? null : new java.sql.Timestamp(date.getTime()).toLocalDateTime();
    }

    @PropertyName("driveDate")
    public java.util.Date getDriveDateDate() {
        return driveDate == null ? null : java.sql.Timestamp.valueOf(driveDate);
    }

    @PropertyName("driveDate")
    public void setDriveDateDate(java.util.Date date) {
        this.driveDate = date == null ? null : new java.sql.Timestamp(date.getTime()).toLocalDateTime();
    }

    @PropertyName("createdAt")
    public java.util.Date getCreatedAtDate() {
        return createdAt == null ? null : java.sql.Timestamp.valueOf(createdAt);
    }

    @PropertyName("createdAt")
    public void setCreatedAtDate(java.util.Date date) {
        this.createdAt = date == null ? null : new java.sql.Timestamp(date.getTime()).toLocalDateTime();
    }

    @PropertyName("updatedAt")
    public java.util.Date getUpdatedAtDate() {
        return updatedAt == null ? null : java.sql.Timestamp.valueOf(updatedAt);
    }

    @PropertyName("updatedAt")
    public void setUpdatedAtDate(java.util.Date date) {
        this.updatedAt = date == null ? null : new java.sql.Timestamp(date.getTime()).toLocalDateTime();
    }
}
