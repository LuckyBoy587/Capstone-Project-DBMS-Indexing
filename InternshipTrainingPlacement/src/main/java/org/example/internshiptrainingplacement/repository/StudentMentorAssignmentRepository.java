package org.example.internshiptrainingplacement.repository;

import java.util.List;
import java.util.Optional;
import org.example.internshiptrainingplacement.entity.StudentMentorAssignment;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StudentMentorAssignmentRepository extends JpaRepository<StudentMentorAssignment, Long> {

    Optional<StudentMentorAssignment> findByStudentStudentIdAndIsActiveTrue(Long studentId);

    List<StudentMentorAssignment> findByMentorMentorIdAndIsActiveTrue(Long mentorId);
}
