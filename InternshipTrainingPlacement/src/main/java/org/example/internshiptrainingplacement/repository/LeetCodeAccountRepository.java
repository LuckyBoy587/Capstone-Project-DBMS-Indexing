package org.example.internshiptrainingplacement.repository;

import java.util.List;
import java.util.Optional;
import org.example.internshiptrainingplacement.entity.LeetCodeAccount;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LeetCodeAccountRepository extends JpaRepository<LeetCodeAccount, Long> {

    Optional<LeetCodeAccount> findByStudentStudentId(Long studentId);

    Optional<LeetCodeAccount> findByLeetcodeUsername(String username);
}
