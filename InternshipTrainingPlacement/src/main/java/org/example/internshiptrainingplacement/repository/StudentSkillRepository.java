package org.example.internshiptrainingplacement.repository;

import com.google.cloud.firestore.*;
import org.example.internshiptrainingplacement.config.FirestoreConfig.FirestoreIdGenerator;
import org.example.internshiptrainingplacement.entity.StudentSkill;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Repository
public class StudentSkillRepository {

    private final Firestore db;
    private final FirestoreIdGenerator idGenerator;

    public StudentSkillRepository(Firestore db, FirestoreIdGenerator idGenerator) {
        this.db = db;
        this.idGenerator = idGenerator;
    }

    public List<StudentSkill> findByStudentStudentIdOrderByUpdatedAtDescSkillIdDesc(Long studentId) {
        List<StudentSkill> list = new ArrayList<>();
        if (studentId == null) return list;
        try {
            QuerySnapshot snap = db.collection("students").document(String.valueOf(studentId))
                    .collection("skills").orderBy("updatedAt", Query.Direction.DESCENDING).get().get();
            for (QueryDocumentSnapshot doc : snap) {
                StudentSkill sk = doc.toObject(StudentSkill.class);
                sk.setSkillId(Long.valueOf(doc.getId()));
                list.add(sk);
            }
        } catch (Exception ignored) {}
        return list;
    }

    public Optional<StudentSkill> findBySkillIdAndStudentStudentId(Long skillId, Long studentId) {
        if (skillId == null || studentId == null) return Optional.empty();
        try {
            DocumentSnapshot doc = db.collection("students").document(String.valueOf(studentId))
                    .collection("skills").document(String.valueOf(skillId)).get().get();
            if (doc.exists()) {
                StudentSkill sk = doc.toObject(StudentSkill.class);
                sk.setSkillId(Long.valueOf(doc.getId()));
                return Optional.of(sk);
            }
        } catch (Exception ignored) {}
        return Optional.empty();
    }

    public long countByStudentStudentIdAndIsVerifiedTrue(Long studentId) {
        if (studentId == null) return 0;
        try {
            AggregateQuerySnapshot snap = db.collection("students").document(String.valueOf(studentId))
                    .collection("skills").whereEqualTo("isVerified", true).count().get().get();
            return snap.getCount();
        } catch (Exception ignored) {}
        return 0;
    }

    public boolean existsByStudentStudentIdAndSkillNameIgnoreCase(Long studentId, String skillName) {
        if (studentId == null || skillName == null) return false;
        try {
            // Case-insensitive check in memory to ensure 100% correct SQL compatibility
            QuerySnapshot snap = db.collection("students").document(String.valueOf(studentId))
                    .collection("skills").get().get();
            for (QueryDocumentSnapshot doc : snap) {
                String name = doc.getString("skillName");
                if (name != null && name.equalsIgnoreCase(skillName)) {
                    return true;
                }
            }
        } catch (Exception ignored) {}
        return false;
    }

    public StudentSkill save(StudentSkill skill) {
        if (skill == null) return null;
        if (skill.getStudentId() == null && skill.getStudent() != null) {
            skill.setStudentId(skill.getStudent().getStudentId());
        }
        if (skill.getStudentId() == null) return skill;
        if (skill.getSkillId() == null) {
            skill.setSkillId(idGenerator.getNextId("skills"));
        }
        db.collection("students").document(String.valueOf(skill.getStudentId()))
                .collection("skills").document(String.valueOf(skill.getSkillId())).set(skill);
        return skill;
    }

    public void delete(StudentSkill skill) {
        if (skill == null || skill.getStudentId() == null || skill.getSkillId() == null) return;
        db.collection("students").document(String.valueOf(skill.getStudentId()))
                .collection("skills").document(String.valueOf(skill.getSkillId())).delete();
    }
}
