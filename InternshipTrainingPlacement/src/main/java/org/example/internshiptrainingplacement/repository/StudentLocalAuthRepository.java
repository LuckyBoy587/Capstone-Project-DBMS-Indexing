package org.example.internshiptrainingplacement.repository;

import java.util.Optional;
import org.example.internshiptrainingplacement.entity.StudentLocalAuth;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface StudentLocalAuthRepository extends JpaRepository<StudentLocalAuth, Long> {
    Optional<StudentLocalAuth> findByEmail(String email);
}
