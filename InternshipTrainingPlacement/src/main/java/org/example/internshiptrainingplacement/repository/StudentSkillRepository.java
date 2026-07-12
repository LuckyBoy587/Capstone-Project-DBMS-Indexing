package org.example.internshiptrainingplacement.repository;

import org.example.internshiptrainingplacement.entity.StudentSkill;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface StudentSkillRepository extends JpaRepository<StudentSkill, Long> {

    List<StudentSkill> findByStudent_StudentIdOrderByUpdatedAtDescSkillIdDesc(Long studentId);

    default List<StudentSkill> findByStudentStudentIdOrderByUpdatedAtDescSkillIdDesc(Long studentId) {
        return findByStudent_StudentIdOrderByUpdatedAtDescSkillIdDesc(studentId);
    }

    Optional<StudentSkill> findBySkillIdAndStudent_StudentId(Long skillId, Long studentId);

    default Optional<StudentSkill> findBySkillIdAndStudentStudentId(Long skillId, Long studentId) {
        return findBySkillIdAndStudent_StudentId(skillId, studentId);
    }

    long countByStudent_StudentIdAndIsVerifiedTrue(Long studentId);

    default long countByStudentStudentIdAndIsVerifiedTrue(Long studentId) {
        return countByStudent_StudentIdAndIsVerifiedTrue(studentId);
    }

    boolean existsByStudent_StudentIdAndSkillNameIgnoreCase(Long studentId, String skillName);

    default boolean existsByStudentStudentIdAndSkillNameIgnoreCase(Long studentId, String skillName) {
        return existsByStudent_StudentIdAndSkillNameIgnoreCase(studentId, skillName);
    }
}
