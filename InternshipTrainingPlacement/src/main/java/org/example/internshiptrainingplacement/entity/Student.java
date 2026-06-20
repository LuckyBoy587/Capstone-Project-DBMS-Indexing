package org.example.internshiptrainingplacement.entity;

import lombok.Getter;
import lombok.Setter;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
public class Student {

    private Long studentId;
    private String fullName;
    private String phone;
    private String collegeRollNo;
    private String department;
    
    // Stored as ClassSection object or reference
    private ClassSection classSection;
    private Integer yearOfStudy;
    private Integer graduationYear;
    
    // BigDecimal cgpa mapped to double for Firestore compatibility
    private Double cgpa;
    
    private String onboardingStatus = "GUEST";
    private Boolean isActive = true;
    
    private String createdAt;
    private String updatedAt;

    // Embedded 1:1 structures
    private StudentGithubAuth githubAuth;
    private StudentCollegeEmailAuth collegeEmailAuth;
    private StudentResume resume;
    
    // Denormalized latest readiness score
    private Double totalScore;

    public Student() {}

    public BigDecimal getCgpa() {
        return cgpa == null ? null : BigDecimal.valueOf(cgpa);
    }

    public void setCgpa(BigDecimal cgpa) {
        this.cgpa = cgpa == null ? null : cgpa.doubleValue();
    }

    public BigDecimal getTotalScore() {
        return totalScore == null ? null : BigDecimal.valueOf(totalScore);
    }

    public void setTotalScore(BigDecimal score) {
        this.totalScore = score == null ? null : score.doubleValue();
    }
}
