package org.example.internshiptrainingplacement.repository;

import java.util.List;
import java.util.Optional;
import org.example.internshiptrainingplacement.entity.StudentSkill;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StudentSkillRepository extends JpaRepository<StudentSkill, Long> {

    List<StudentSkill> findByStudentStudentIdOrderByUpdatedAtDescSkillIdDesc(Long studentId);

    Optional<StudentSkill> findBySkillIdAndStudentStudentId(Long skillId, Long studentId);

    long countByStudentStudentIdAndIsVerifiedTrue(Long studentId);

    boolean existsByStudentStudentIdAndSkillNameIgnoreCase(Long studentId, String skillName);
}
