package org.example.internshiptrainingplacement.repository;

import java.util.Optional;
import org.example.internshiptrainingplacement.entity.Company;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CompanyRepository extends JpaRepository<Company, Long> {

    Optional<Company> findByRecruiterEmailIgnoreCase(String recruiterEmail);

    boolean existsByRecruiterEmailIgnoreCase(String recruiterEmail);
}
