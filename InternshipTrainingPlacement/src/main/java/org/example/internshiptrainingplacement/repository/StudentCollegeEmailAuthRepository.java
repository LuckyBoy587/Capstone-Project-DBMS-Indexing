package org.example.internshiptrainingplacement.repository;

import java.util.Optional;
import org.example.internshiptrainingplacement.entity.StudentCollegeEmailAuth;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface StudentCollegeEmailAuthRepository extends JpaRepository<StudentCollegeEmailAuth, Long> {
    Optional<StudentCollegeEmailAuth> findByCollegeEmail(String collegeEmail);
    Optional<StudentCollegeEmailAuth> findByGoogleSub(String googleSub);
}
