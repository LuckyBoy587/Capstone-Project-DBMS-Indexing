package org.example.internshiptrainingplacement.repository;

import org.example.internshiptrainingplacement.entity.StudentCollegeEmailAuth;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface StudentCollegeEmailAuthRepository extends JpaRepository<StudentCollegeEmailAuth, Long> {

    Optional<StudentCollegeEmailAuth> findByCollegeEmail(String collegeEmail);

    Optional<StudentCollegeEmailAuth> findByGoogleSub(String googleSub);
}
