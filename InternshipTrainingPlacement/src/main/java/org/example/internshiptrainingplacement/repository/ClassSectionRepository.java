package org.example.internshiptrainingplacement.repository;

import org.example.internshiptrainingplacement.entity.ClassSection;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ClassSectionRepository extends JpaRepository<ClassSection, String> {

    Optional<ClassSection> findByDepartmentAndSectionAndYear(String department, String section, Integer year);
}
