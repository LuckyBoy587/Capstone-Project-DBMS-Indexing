package org.example.internshiptrainingplacement.repository;

import com.google.cloud.firestore.Firestore;
import com.google.cloud.firestore.QuerySnapshot;
import org.example.internshiptrainingplacement.entity.Student;
import org.example.internshiptrainingplacement.entity.StudentGithubAuth;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public class StudentGithubAuthRepository {

    private final Firestore db;
    private final StudentRepository studentRepository;

    public StudentGithubAuthRepository(Firestore db, StudentRepository studentRepository) {
        this.db = db;
        this.studentRepository = studentRepository;
    }

    public Optional<StudentGithubAuth> findById(Long studentId) {
        return studentRepository.findById(studentId).map(Student::getGithubAuth);
    }

    public Optional<StudentGithubAuth> findByGithubId(String githubId) {
        if (githubId == null) return Optional.empty();
        try {
            QuerySnapshot snap = db.collection("students")
                    .whereEqualTo("githubAuth.githubId", githubId)
                    .limit(1)
                    .get().get();
            if (!snap.isEmpty()) {
                Student s = snap.getDocuments().get(0).toObject(Student.class);
                return Optional.ofNullable(s.getGithubAuth());
            }
        } catch (Exception ignored) {}
        return Optional.empty();
    }

    public StudentGithubAuth save(StudentGithubAuth auth) {
        if (auth == null) return null;
        if (auth.getStudentId() == null && auth.getStudent() != null) {
            auth.setStudentId(auth.getStudent().getStudentId());
        }
        if (auth.getStudentId() == null) return auth;
        studentRepository.findById(auth.getStudentId()).ifPresent(student -> {
            student.setGithubAuth(auth);
            studentRepository.save(student);
        });
        return auth;
    }

    public void delete(StudentGithubAuth auth) {
        if (auth == null || auth.getStudentId() == null) return;
        studentRepository.findById(auth.getStudentId()).ifPresent(student -> {
            student.setGithubAuth(null);
            studentRepository.save(student);
        });
    }
}
