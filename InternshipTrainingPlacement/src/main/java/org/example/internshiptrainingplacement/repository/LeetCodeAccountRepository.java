package org.example.internshiptrainingplacement.repository;

import org.example.internshiptrainingplacement.entity.LeetCodeAccount;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface LeetCodeAccountRepository extends JpaRepository<LeetCodeAccount, Long> {

    Optional<LeetCodeAccount> findByStudent_StudentId(Long studentId);

    default Optional<LeetCodeAccount> findByStudentStudentId(Long studentId) {
        return findByStudent_StudentId(studentId);
    }

    Optional<LeetCodeAccount> findByLeetcodeUsername(String username);
}
