package org.example.internshiptrainingplacement.repository;

import java.util.Optional;
import org.example.internshiptrainingplacement.entity.ClassSection;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ClassSectionRepository extends JpaRepository<ClassSection, String> {
  Optional<ClassSection> findByDepartmentAndSectionAndYear(
    String department, String section, int year
  );
}
