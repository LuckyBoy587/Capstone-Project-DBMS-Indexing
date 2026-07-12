package org.example.internshiptrainingplacement.config;

import org.example.internshiptrainingplacement.entity.PlacementCellUser;
import org.example.internshiptrainingplacement.entity.FacultyMentor;
import org.example.internshiptrainingplacement.entity.Company;
import org.example.internshiptrainingplacement.repository.PlacementCellUserRepository;
import org.example.internshiptrainingplacement.repository.FacultyMentorRepository;
import org.example.internshiptrainingplacement.repository.CompanyRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class DatabaseSeeder implements CommandLineRunner {

    private static final Logger logger = LoggerFactory.getLogger(DatabaseSeeder.class);

    private final PlacementCellUserRepository placementCellUserRepository;
    private final FacultyMentorRepository facultyMentorRepository;
    private final CompanyRepository companyRepository;
    private final org.example.internshiptrainingplacement.repository.AssessmentSchemeRepository assessmentSchemeRepository;

    @Value("${app.seed-data.enabled}")
    private boolean seedDataEnabled;

    public DatabaseSeeder(PlacementCellUserRepository placementCellUserRepository,
                          FacultyMentorRepository facultyMentorRepository,
                          CompanyRepository companyRepository,
                          org.example.internshiptrainingplacement.repository.AssessmentSchemeRepository assessmentSchemeRepository) {
        this.placementCellUserRepository = placementCellUserRepository;
        this.facultyMentorRepository = facultyMentorRepository;
        this.companyRepository = companyRepository;
        this.assessmentSchemeRepository = assessmentSchemeRepository;
    }

    @Override
    public void run(String... args) {
        if (!seedDataEnabled) return;
        seedPlacementUsers();
        seedMentors();
        seedCompanies();
        seedAssessmentSchemes();
    }

    private void seedPlacementUsers() {
        if (placementCellUserRepository.findAll().isEmpty()) {
            logger.info("Seeding default placement cell users into Firestore...");
            PlacementCellUser admin = new PlacementCellUser();
            admin.setPlacementUserId(1L);
            admin.setFullName("Placement Cell Admin");
            admin.setEmail("placement@skcet.ac.in");
            // password is "password"
            admin.setPasswordHash("{bcrypt}$2a$12$pdnZJhoVC9xl5TBxPSbrg.VTKmkZYtpoxTF8CbWoQ7I584ePW5y1K");
            admin.setIsActive(true);
            placementCellUserRepository.save(admin);
            logger.info("Placement cell user seeded successfully.");
        }
    }

    private void seedMentors() {
        if (facultyMentorRepository.findAll().isEmpty()) {
            logger.info("Seeding default faculty mentors into Firestore...");
            FacultyMentor mentor = new FacultyMentor();
            mentor.setMentorId(1L);
            mentor.setFullName("Dr. Priya Raman");
            mentor.setEmail("mentor1@skcet.ac.in");
            mentor.setDepartment("IT");
            // password is "password"
            mentor.setPasswordHash("{bcrypt}$2a$12$pdnZJhoVC9xl5TBxPSbrg.VTKmkZYtpoxTF8CbWoQ7I584ePW5y1K");
            mentor.setIsActive(true);
            facultyMentorRepository.save(mentor);
            logger.info("Faculty mentor seeded successfully.");
        }
    }

    private void seedCompanies() {
        if (companyRepository.findAll().isEmpty()) {
            logger.info("Seeding default companies into Firestore...");
            Company c1 = new Company();
            c1.setCompanyId(1L);
            c1.setCompanyName("Asteria Tech");
            c1.setIndustry("Product");
            c1.setWebsiteUrl("https://asteria.example.com");
            c1.setRecruiterEmail("recruiting@asteria.example.com");
            companyRepository.save(c1);

            Company c2 = new Company();
            c2.setCompanyId(2L);
            c2.setCompanyName("NexFin Labs");
            c2.setIndustry("Fintech");
            c2.setWebsiteUrl("https://nexfin.example.com");
            c2.setRecruiterEmail("talent@nexfin.example.com");
            companyRepository.save(c2);

            Company c3 = new Company();
            c3.setCompanyId(3L);
            c3.setCompanyName("CloudOrbit Systems");
            c3.setIndustry("SaaS");
            c3.setWebsiteUrl("https://cloudorbit.example.com");
            c3.setRecruiterEmail("jobs@cloudorbit.example.com");
            companyRepository.save(c3);

            logger.info("Companies seeded successfully.");
        }
    }

    private void seedAssessmentSchemes() {
        if (assessmentSchemeRepository.findAll().isEmpty()) {
            logger.info("Seeding default assessment schemes into Firestore...");
            
            // 1. THEORY
            org.example.internshiptrainingplacement.entity.AssessmentScheme theory = new org.example.internshiptrainingplacement.entity.AssessmentScheme();
            theory.setSchemeId(1L);
            theory.setSchemeName("SKCET_DEFAULT_2026");
            theory.setSubjectType("THEORY");
            theory.setCia1Max(java.math.BigDecimal.valueOf(50.0));
            theory.setCia2Max(java.math.BigDecimal.valueOf(50.0));
            theory.setPracticalMax(java.math.BigDecimal.valueOf(0.0));
            theory.setFinalMax(java.math.BigDecimal.valueOf(100.0));
            theory.setCia1Weight(java.math.BigDecimal.valueOf(15.0));
            theory.setCia2Weight(java.math.BigDecimal.valueOf(15.0));
            theory.setPracticalWeight(java.math.BigDecimal.valueOf(0.0));
            theory.setFinalWeight(java.math.BigDecimal.valueOf(70.0));
            theory.setPassRules("Pass if final_exam >= 40 and overall >= 50");
            theory.setIsActive(true);
            theory.setCreatedAt(java.time.LocalDateTime.now());
            theory.setUpdatedAt(java.time.LocalDateTime.now());
            assessmentSchemeRepository.save(theory);

            // 2. PRACTICAL
            org.example.internshiptrainingplacement.entity.AssessmentScheme practical = new org.example.internshiptrainingplacement.entity.AssessmentScheme();
            practical.setSchemeId(2L);
            practical.setSchemeName("SKCET_DEFAULT_2026");
            practical.setSubjectType("PRACTICAL");
            practical.setCia1Max(java.math.BigDecimal.valueOf(50.0));
            practical.setCia2Max(java.math.BigDecimal.valueOf(50.0));
            practical.setPracticalMax(java.math.BigDecimal.valueOf(100.0));
            practical.setFinalMax(java.math.BigDecimal.valueOf(100.0));
            practical.setCia1Weight(java.math.BigDecimal.valueOf(15.0));
            practical.setCia2Weight(java.math.BigDecimal.valueOf(15.0));
            practical.setPracticalWeight(java.math.BigDecimal.valueOf(35.0));
            practical.setFinalWeight(java.math.BigDecimal.valueOf(35.0));
            practical.setPassRules("Pass if practical_exam + final_exam >= 50");
            practical.setIsActive(true);
            practical.setCreatedAt(java.time.LocalDateTime.now());
            practical.setUpdatedAt(java.time.LocalDateTime.now());
            assessmentSchemeRepository.save(practical);

            // 3. THEORY_PRACTICAL
            org.example.internshiptrainingplacement.entity.AssessmentScheme theoryPractical = new org.example.internshiptrainingplacement.entity.AssessmentScheme();
            theoryPractical.setSchemeId(3L);
            theoryPractical.setSchemeName("SKCET_DEFAULT_2026");
            theoryPractical.setSubjectType("THEORY_PRACTICAL");
            theoryPractical.setCia1Max(java.math.BigDecimal.valueOf(50.0));
            theoryPractical.setCia2Max(java.math.BigDecimal.valueOf(50.0));
            theoryPractical.setPracticalMax(java.math.BigDecimal.valueOf(100.0));
            theoryPractical.setFinalMax(java.math.BigDecimal.valueOf(100.0));
            theoryPractical.setCia1Weight(java.math.BigDecimal.valueOf(10.0));
            theoryPractical.setCia2Weight(java.math.BigDecimal.valueOf(10.0));
            theoryPractical.setPracticalWeight(java.math.BigDecimal.valueOf(20.0));
            theoryPractical.setFinalWeight(java.math.BigDecimal.valueOf(60.0));
            theoryPractical.setPassRules("Pass if final_exam >= 40 and overall >= 50");
            theoryPractical.setIsActive(true);
            theoryPractical.setCreatedAt(java.time.LocalDateTime.now());
            theoryPractical.setUpdatedAt(java.time.LocalDateTime.now());
            assessmentSchemeRepository.save(theoryPractical);

            logger.info("Assessment schemes seeded successfully.");
        }
    }
}
