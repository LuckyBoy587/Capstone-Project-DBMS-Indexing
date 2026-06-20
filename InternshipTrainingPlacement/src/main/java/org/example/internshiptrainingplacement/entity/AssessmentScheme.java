package org.example.internshiptrainingplacement.entity;

import com.google.cloud.firestore.annotation.Exclude;
import com.google.cloud.firestore.annotation.PropertyName;
import lombok.Getter;
import lombok.Setter;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
public class AssessmentScheme {

    private Long schemeId;
    private String schemeName;
    private String subjectType;

    private Double cia1Max = 50.0;
    private Double cia2Max = 50.0;
    private Double practicalMax = 0.0;
    private Double finalMax = 100.0;

    private Double cia1Weight = 0.0;
    private Double cia2Weight = 0.0;
    private Double practicalWeight = 0.0;
    private Double finalWeight = 0.0;

    private String passRules;
    private Boolean isActive = true;
    @Exclude
    private LocalDateTime createdAt;
    @Exclude
    private LocalDateTime updatedAt;

    public AssessmentScheme() {}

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

    public BigDecimal getCia1Max() { return cia1Max == null ? null : BigDecimal.valueOf(cia1Max); }
    public void setCia1Max(BigDecimal val) { this.cia1Max = val == null ? null : val.doubleValue(); }

    public BigDecimal getCia2Max() { return cia2Max == null ? null : BigDecimal.valueOf(cia2Max); }
    public void setCia2Max(BigDecimal val) { this.cia2Max = val == null ? null : val.doubleValue(); }

    public BigDecimal getPracticalMax() { return practicalMax == null ? null : BigDecimal.valueOf(practicalMax); }
    public void setPracticalMax(BigDecimal val) { this.practicalMax = val == null ? null : val.doubleValue(); }

    public BigDecimal getFinalMax() { return finalMax == null ? null : BigDecimal.valueOf(finalMax); }
    public void setFinalMax(BigDecimal val) { this.finalMax = val == null ? null : val.doubleValue(); }

    public BigDecimal getCia1Weight() { return cia1Weight == null ? null : BigDecimal.valueOf(cia1Weight); }
    public void setCia1Weight(BigDecimal val) { this.cia1Weight = val == null ? null : val.doubleValue(); }

    public BigDecimal getCia2Weight() { return cia2Weight == null ? null : BigDecimal.valueOf(cia2Weight); }
    public void setCia2Weight(BigDecimal val) { this.cia2Weight = val == null ? null : val.doubleValue(); }

    public BigDecimal getPracticalWeight() { return practicalWeight == null ? null : BigDecimal.valueOf(practicalWeight); }
    public void setPracticalWeight(BigDecimal val) { this.practicalWeight = val == null ? null : val.doubleValue(); }

    public BigDecimal getFinalWeight() { return finalWeight == null ? null : BigDecimal.valueOf(finalWeight); }
    public void setFinalWeight(BigDecimal val) { this.finalWeight = val == null ? null : val.doubleValue(); }
}
