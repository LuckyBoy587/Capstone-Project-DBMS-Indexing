package org.example.internshiptrainingplacement.repository;

import java.util.Optional;
import org.example.internshiptrainingplacement.entity.StudentGithubAuth;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface StudentGithubAuthRepository extends JpaRepository<StudentGithubAuth, Long> {
    Optional<StudentGithubAuth> findByGithubId(String githubId);
}
