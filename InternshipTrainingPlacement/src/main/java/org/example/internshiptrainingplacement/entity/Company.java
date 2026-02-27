package org.example.internshiptrainingplacement.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "COMPANY")
@Getter
@Setter
public class Company {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "company_id")
    private Long companyId;

    @Column(name = "company_name", nullable = false, length = 100)
    private String companyName;

    @Column(name = "industry", length = 60)
    private String industry;

    @Column(name = "website_url", length = 255)
    private String websiteUrl;

    @Column(name = "min_cgpa_required", nullable = false, precision = 4, scale = 2)
    private BigDecimal minCgpaRequired;

    @Column(name = "min_readiness_score", nullable = false, precision = 5, scale = 2)
    private BigDecimal minReadinessScore;

    @Column(name = "required_skills_csv")
    private String requiredSkillsCsv;

    @Column(name = "recruiter_email", length = 150)
    private String recruiterEmail;

    @Column(name = "created_at", insertable = false, updatable = false)
    private LocalDateTime createdAt;
}
