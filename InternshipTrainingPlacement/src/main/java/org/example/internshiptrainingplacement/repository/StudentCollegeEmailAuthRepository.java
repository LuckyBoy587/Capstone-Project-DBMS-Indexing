package org.example.internshiptrainingplacement.repository;

import com.google.cloud.firestore.Firestore;
import com.google.cloud.firestore.QuerySnapshot;
import org.example.internshiptrainingplacement.entity.Student;
import org.example.internshiptrainingplacement.entity.StudentCollegeEmailAuth;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public class StudentCollegeEmailAuthRepository {

    private final Firestore db;
    private final StudentRepository studentRepository;

    public StudentCollegeEmailAuthRepository(Firestore db, StudentRepository studentRepository) {
        this.db = db;
        this.studentRepository = studentRepository;
    }

    public Optional<StudentCollegeEmailAuth> findById(Long studentId) {
        return studentRepository.findById(studentId).map(Student::getCollegeEmailAuth);
    }

    public Optional<StudentCollegeEmailAuth> findByCollegeEmail(String collegeEmail) {
        if (collegeEmail == null) return Optional.empty();
        try {
            QuerySnapshot snap = db.collection("students")
                    .whereEqualTo("collegeEmailAuth.collegeEmail", collegeEmail)
                    .limit(1)
                    .get().get();
            if (!snap.isEmpty()) {
                Student s = snap.getDocuments().get(0).toObject(Student.class);
                return Optional.ofNullable(s.getCollegeEmailAuth());
            }
        } catch (Exception ignored) {}
        return Optional.empty();
    }

    public Optional<StudentCollegeEmailAuth> findByGoogleSub(String googleSub) {
        if (googleSub == null) return Optional.empty();
        try {
            QuerySnapshot snap = db.collection("students")
                    .whereEqualTo("collegeEmailAuth.googleSub", googleSub)
                    .limit(1)
                    .get().get();
            if (!snap.isEmpty()) {
                Student s = snap.getDocuments().get(0).toObject(Student.class);
                return Optional.ofNullable(s.getCollegeEmailAuth());
            }
        } catch (Exception ignored) {}
        return Optional.empty();
    }

    public StudentCollegeEmailAuth save(StudentCollegeEmailAuth auth) {
        if (auth == null) return null;
        if (auth.getStudentId() == null && auth.getStudent() != null) {
            auth.setStudentId(auth.getStudent().getStudentId());
        }
        if (auth.getStudentId() == null) return auth;
        studentRepository.findById(auth.getStudentId()).ifPresent(student -> {
            student.setCollegeEmailAuth(auth);
            studentRepository.save(student);
        });
        return auth;
    }

    public void delete(StudentCollegeEmailAuth auth) {
        if (auth == null || auth.getStudentId() == null) return;
        studentRepository.findById(auth.getStudentId()).ifPresent(student -> {
            student.setCollegeEmailAuth(null);
            studentRepository.save(student);
        });
    }
}
