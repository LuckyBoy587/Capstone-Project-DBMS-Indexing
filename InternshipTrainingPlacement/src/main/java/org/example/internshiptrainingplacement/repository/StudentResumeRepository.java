package org.example.internshiptrainingplacement.repository;

import com.google.cloud.firestore.Firestore;
import org.example.internshiptrainingplacement.entity.Student;
import org.example.internshiptrainingplacement.entity.StudentResume;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public class StudentResumeRepository {

    private final Firestore db;
    private final StudentRepository studentRepository;

    public StudentResumeRepository(Firestore db, StudentRepository studentRepository) {
        this.db = db;
        this.studentRepository = studentRepository;
    }

    public Optional<StudentResume> findByStudentStudentId(Long studentId) {
        return studentRepository.findById(studentId).map(Student::getResume);
    }

    public StudentResume save(StudentResume resume) {
        if (resume == null || resume.getStudentId() == null) return resume;
        studentRepository.findById(resume.getStudentId()).ifPresent(student -> {
            student.setResume(resume);
            studentRepository.save(student);
        });
        return resume;
    }

    public void delete(StudentResume resume) {
        if (resume == null || resume.getStudentId() == null) return;
        studentRepository.findById(resume.getStudentId()).ifPresent(student -> {
            student.setResume(null);
            studentRepository.save(student);
        });
    }
}