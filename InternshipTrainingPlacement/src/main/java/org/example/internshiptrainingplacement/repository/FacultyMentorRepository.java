package org.example.internshiptrainingplacement.repository;

import java.util.List;
import org.example.internshiptrainingplacement.entity.FacultyMentor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface FacultyMentorRepository extends JpaRepository<FacultyMentor, Long> {
    Optional<FacultyMentor> findByEmailIgnoreCase(String email);

    Optional<FacultyMentor> findByEmailIgnoreCaseAndIsActiveTrue(String email);

    List<FacultyMentor> findAllByDepartmentIgnoreCaseAndIsActiveTrue(String department);
}
