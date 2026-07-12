package org.example.internshiptrainingplacement.config;

import org.example.internshiptrainingplacement.entity.PlacementCellUser;
import org.example.internshiptrainingplacement.entity.FacultyMentor;
import org.example.internshiptrainingplacement.entity.Company;
import org.example.internshiptrainingplacement.repository.PlacementCellUserRepository;
import org.example.internshiptrainingplacement.repository.FacultyMentorRepository;
import org.example.internshiptrainingplacement.repository.CompanyRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class DatabaseSeeder implements CommandLineRunner {

    private static final Logger logger = LoggerFactory.getLogger(DatabaseSeeder.class);

    private final PlacementCellUserRepository placementCellUserRepository;
    private final FacultyMentorRepository facultyMentorRepository;
    private final CompanyRepository companyRepository;

    public DatabaseSeeder(PlacementCellUserRepository placementCellUserRepository,
                          FacultyMentorRepository facultyMentorRepository,
                          CompanyRepository companyRepository) {
        this.placementCellUserRepository = placementCellUserRepository;
        this.facultyMentorRepository = facultyMentorRepository;
        this.companyRepository = companyRepository;
    }

    @Override
    public void run(String... args) throws Exception {
        seedPlacementUsers();
        seedMentors();
        seedCompanies();
    }

    private void seedPlacementUsers() {
        if (placementCellUserRepository.findAll().isEmpty()) {
            logger.info("Seeding default placement cell users into Firestore...");
            PlacementCellUser admin = new PlacementCellUser();
            admin.setPlacementUserId(1L);
            admin.setFullName("Placement Cell Admin");
            admin.setEmail("placement@skcet.ac.in");
            // password is "password"
            admin.setPasswordHash("{bcrypt}$2a$10$ZX4HDcj4JIOCycBzN0NNvOUPE6N.X5Awde6eMwveT9zALD1tmfXIS");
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
            mentor.setPasswordHash("{bcrypt}$2a$10$ZX4HDcj4JIOCycBzN0NNvOUPE6N.X5Awde6eMwveT9zALD1tmfXIS");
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
}
