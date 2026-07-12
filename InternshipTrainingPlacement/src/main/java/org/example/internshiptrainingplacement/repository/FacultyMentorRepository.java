package org.example.internshiptrainingplacement.repository;

import org.example.internshiptrainingplacement.entity.ClassSection;
import org.example.internshiptrainingplacement.entity.FacultyMentor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.Set;

@Repository
public interface FacultyMentorRepository extends JpaRepository<FacultyMentor, Long> {

    Optional<FacultyMentor> findByEmailIgnoreCase(String email);

    Optional<FacultyMentor> findByEmailIgnoreCaseAndIsActiveTrue(String email);

    @Query("SELECT m FROM FacultyMentor m WHERE UPPER(m.department) = UPPER(:department) AND m.isActive = true")
    List<FacultyMentor> findAllByDepartmentIgnoreCaseAndIsActiveTrue(@Param("department") String department);

    @Query("SELECT m FROM FacultyMentor m WHERE m.isActive = true AND UPPER(trim(m.department)) IN :upperDepartments")
    List<FacultyMentor> findActiveByDepartmentInUpper(@Param("upperDepartments") java.util.Collection<String> upperDepartments);

    default List<FacultyMentor> findAllActiveByDepartmentIn(Set<String> departments) {
        if (departments == null || departments.isEmpty()) return java.util.Collections.emptyList();
        List<String> upperDepts = departments.stream()
                .filter(java.util.Objects::nonNull)
                .map(d -> d.trim().toUpperCase())
                .toList();
        return findActiveByDepartmentInUpper(upperDepts);
    }

    Optional<FacultyMentor> findByClassSection(ClassSection classSection);
}
