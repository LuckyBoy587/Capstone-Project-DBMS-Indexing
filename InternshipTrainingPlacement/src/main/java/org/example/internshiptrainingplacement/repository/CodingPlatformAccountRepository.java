package org.example.internshiptrainingplacement.repository;

import java.util.Optional;
import org.example.internshiptrainingplacement.entity.CodingPlatformAccount;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CodingPlatformAccountRepository extends JpaRepository<CodingPlatformAccount, Long> {

    Optional<CodingPlatformAccount> findByStudentStudentId(Long studentId);
}