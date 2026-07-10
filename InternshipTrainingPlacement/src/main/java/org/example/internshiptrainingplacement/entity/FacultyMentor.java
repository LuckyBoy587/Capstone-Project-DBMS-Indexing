package org.example.internshiptrainingplacement.entity;

import com.google.cloud.firestore.annotation.Exclude;
import com.google.cloud.firestore.annotation.PropertyName;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDateTime;

@Getter
@Setter
public class FacultyMentor {

    private Long mentorId;
    private String fullName;
    private String department = "GEN";

    private String classSectionId;
    @Exclude
    private ClassSection classSection; // reference helper

    private String email;
    private String passwordHash;
    private Boolean isActive = true;
    @Exclude
    private LocalDateTime createdAt;

    public FacultyMentor() {}

    @Exclude
    public ClassSection getClassSection() {
        if (classSection == null && classSectionId != null) {
            classSection = new ClassSection();
            classSection.setId(classSectionId);
        }
        return classSection;
    }

    @Exclude
    public void setClassSection(ClassSection classSection) {
        this.classSection = classSection;
        if (classSection != null) {
            this.classSectionId = classSection.getId();
        }
    }

    @Exclude
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    @Exclude
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    @PropertyName("createdAt")
    public java.util.Date getCreatedAtDate() {
        return createdAt == null ? null : java.sql.Timestamp.valueOf(createdAt);
    }

    @PropertyName("createdAt")
    public void setCreatedAtDate(java.util.Date date) {
        this.createdAt = date == null ? null : new java.sql.Timestamp(date.getTime()).toLocalDateTime();
    }
}
