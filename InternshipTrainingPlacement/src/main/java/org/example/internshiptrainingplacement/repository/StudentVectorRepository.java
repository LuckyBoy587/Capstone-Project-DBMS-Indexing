package org.example.internshiptrainingplacement.repository;

import org.example.internshiptrainingplacement.entity.StudentVector;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface StudentVectorRepository extends JpaRepository<StudentVector, Long> {
}
