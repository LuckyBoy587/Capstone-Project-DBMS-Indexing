package org.example.internshiptrainingplacement.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.math.BigDecimal;

@Getter
@Setter
@Entity
@Table(name = "students")
public class Student {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long studentId;
    private String fullName;
    private String phone;
    private String collegeRollNo;
    private String department;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "class_section_id")
    private ClassSection classSection;
    
    private Integer yearOfStudy;
    private Integer graduationYear;
    
    private Double cgpa;
    
    private String onboardingStatus = "GUEST";
    private Boolean isActive = true;
    
    private String createdAt;
    private String updatedAt;

    @OneToOne(mappedBy = "student", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private StudentGithubAuth githubAuth;

    @OneToOne(mappedBy = "student", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private StudentCollegeEmailAuth collegeEmailAuth;

    @OneToOne(mappedBy = "student", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private StudentResume resume;
    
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
