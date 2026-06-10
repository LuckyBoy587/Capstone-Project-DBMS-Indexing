package org.example.internshiptrainingplacement.repository;

import java.util.List;
import java.util.Set;
import org.example.internshiptrainingplacement.entity.FacultyMentor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

@Repository
public interface FacultyMentorRepository extends JpaRepository<FacultyMentor, Long> {
    Optional<FacultyMentor> findByEmailIgnoreCase(String email);

    Optional<FacultyMentor> findByEmailIgnoreCaseAndIsActiveTrue(String email);

    List<FacultyMentor> findAllByDepartmentIgnoreCaseAndIsActiveTrue(String department);

    @Query("SELECT m FROM FacultyMentor m WHERE m.isActive = true AND UPPER(TRIM(m.department)) IN :departments")
    List<FacultyMentor> findAllActiveByDepartmentIn(@Param("departments") Set<String> departments);

    Optional<FacultyMentor> findByClassSection(org.example.internshiptrainingplacement.entity.ClassSection classSection);
}
