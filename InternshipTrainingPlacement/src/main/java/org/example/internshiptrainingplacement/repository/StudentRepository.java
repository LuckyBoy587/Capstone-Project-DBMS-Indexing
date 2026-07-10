package org.example.internshiptrainingplacement.repository;

import com.google.api.core.ApiFuture;
import com.google.cloud.firestore.*;
import org.example.internshiptrainingplacement.config.FirestoreConfig.FirestoreIdGenerator;
import org.example.internshiptrainingplacement.entity.ClassSection;
import org.example.internshiptrainingplacement.entity.Student;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.util.*;
import java.util.concurrent.ExecutionException;

@Repository
public class StudentRepository {

    private final Firestore db;
    private final FirestoreIdGenerator idGenerator;

    public StudentRepository(Firestore db, FirestoreIdGenerator idGenerator) {
        this.db = db;
        this.idGenerator = idGenerator;
    }

    public List<Student> findAll() {
        List<Student> list = new ArrayList<>();
        try {
            QuerySnapshot snap = db.collection("students").get().get();
            for (QueryDocumentSnapshot doc : snap) {
                Student s = doc.toObject(Student.class);
                s.setStudentId(Long.valueOf(doc.getId()));
                list.add(s);
            }
        } catch (Exception e) {
            // handle error
        }
        return list;
    }

    public Optional<Student> findById(Long id) {
        if (id == null) return Optional.empty();
        try {
            DocumentSnapshot doc = db.collection("students").document(String.valueOf(id)).get().get();
            if (doc.exists()) {
                Student s = doc.toObject(Student.class);
                s.setStudentId(Long.valueOf(doc.getId()));
                return Optional.of(s);
            }
        } catch (Exception e) {
            // handle
        }
        return Optional.empty();
    }

    public Student save(Student student) {
        if (student.getStudentId() == null) {
            // Check unique constraints (collegeRollNo)
            if (student.getCollegeRollNo() != null) {
                try {
                    QuerySnapshot snap = db.collection("students")
                            .whereEqualTo("collegeRollNo", student.getCollegeRollNo())
                            .get().get();
                    if (!snap.isEmpty()) {
                        throw new IllegalArgumentException("College Roll Number already exists!");
                    }
                } catch (Exception ignored) {}
            }
            student.setStudentId(idGenerator.getNextId("students"));
        }
        try {
            db.collection("students").document(String.valueOf(student.getStudentId())).set(student).get();
        } catch (Exception e) {
            throw new RuntimeException("Failed to save student to Firestore: " + e.getMessage(), e);
        }
        return student;
    }

    public void delete(Student student) {
        if (student != null && student.getStudentId() != null) {
            deleteById(student.getStudentId());
        }
    }

    public void deleteById(Long id) {
        if (id == null) return;
        DocumentReference ref = db.collection("students").document(String.valueOf(id));
        
        // Manual Cascade Deletion of subcollections
        try {
            // Delete skills subcollection
            Iterable<DocumentReference> skills = ref.collection("skills").listDocuments();
            for (DocumentReference skill : skills) {
                skill.delete();
            }
            // Delete semesters subcollection
            Iterable<DocumentReference> semesters = ref.collection("semesters").listDocuments();
            for (DocumentReference sem : semesters) {
                // Delete semester subjects subcollection
                Iterable<DocumentReference> subjects = sem.collection("subjects").listDocuments();
                for (DocumentReference sub : subjects) {
                    sub.delete();
                }
                // Delete semester auditLogs subcollection
                Iterable<DocumentReference> audits = sem.collection("auditLogs").listDocuments();
                for (DocumentReference aud : audits) {
                    aud.delete();
                }
                sem.delete();
            }
            // Delete readinessScores subcollection
            Iterable<DocumentReference> scores = ref.collection("readinessScores").listDocuments();
            for (DocumentReference score : scores) {
                score.delete();
            }
        } catch (Exception ignored) {}
        
        ref.delete();
    }

    public List<Student> findByClassSection(ClassSection classSection) {
        List<Student> list = new ArrayList<>();
        if (classSection == null || classSection.getId() == null) return list;
        try {
            QuerySnapshot snap = db.collection("students")
                    .whereEqualTo("classSection.id", classSection.getId())
                    .get().get();
            for (QueryDocumentSnapshot doc : snap) {
                Student s = doc.toObject(Student.class);
                s.setStudentId(Long.valueOf(doc.getId()));
                list.add(s);
            }
        } catch (Exception ignored) {}
        return list;
    }

    public Optional<Student> findByGithubEmailAndIsActiveTrue(String email) {
        if (email == null) return Optional.empty();
        try {
            QuerySnapshot snap = db.collection("students")
                    .whereEqualTo("githubAuth.email", email)
                    .whereEqualTo("isActive", true)
                    .limit(1)
                    .get().get();
            if (!snap.isEmpty()) {
                DocumentSnapshot doc = snap.getDocuments().get(0);
                Student s = doc.toObject(Student.class);
                s.setStudentId(Long.valueOf(doc.getId()));
                return Optional.of(s);
            }
        } catch (Exception ignored) {}
        return Optional.empty();
    }

    public Optional<Student> findByCollegeEmailAndIsActiveTrue(String email) {
        if (email == null) return Optional.empty();
        try {
            QuerySnapshot snap = db.collection("students")
                    .whereEqualTo("collegeEmailAuth.collegeEmail", email)
                    .whereEqualTo("isActive", true)
                    .limit(1)
                    .get().get();
            if (!snap.isEmpty()) {
                DocumentSnapshot doc = snap.getDocuments().get(0);
                Student s = doc.toObject(Student.class);
                s.setStudentId(Long.valueOf(doc.getId()));
                return Optional.of(s);
            }
        } catch (Exception ignored) {}
        return Optional.empty();
    }

    public Optional<Student> findByGithubEmail(String email) {
        if (email == null) return Optional.empty();
        try {
            QuerySnapshot snap = db.collection("students")
                    .whereEqualTo("githubAuth.email", email)
                    .limit(1)
                    .get().get();
            if (!snap.isEmpty()) {
                DocumentSnapshot doc = snap.getDocuments().get(0);
                Student s = doc.toObject(Student.class);
                s.setStudentId(Long.valueOf(doc.getId()));
                return Optional.of(s);
            }
        } catch (Exception ignored) {}
        return Optional.empty();
    }

    public Optional<Student> findByCollegeEmail(String email) {
        if (email == null) return Optional.empty();
        try {
            QuerySnapshot snap = db.collection("students")
                    .whereEqualTo("collegeEmailAuth.collegeEmail", email)
                    .limit(1)
                    .get().get();
            if (!snap.isEmpty()) {
                DocumentSnapshot doc = snap.getDocuments().get(0);
                Student s = doc.toObject(Student.class);
                s.setStudentId(Long.valueOf(doc.getId()));
                return Optional.of(s);
            }
        } catch (Exception ignored) {}
        return Optional.empty();
    }

    public Optional<Student> findByAnyEmailAndIsActiveTrue(String email) {
        if (email == null) return Optional.empty();
        // Try college email first
        Optional<Student> student = findByCollegeEmailAndIsActiveTrue(email);
        if (student.isPresent()) return student;
        // Try github email second
        return findByGithubEmailAndIsActiveTrue(email);
    }

    public Page<Student> findStudentsByDepartmentValuesAndAcademicYear(Set<String> departmentValues,
                                                                        Integer academicYear,
                                                                        Pageable pageable) {
        List<Student> results = new ArrayList<>();
        try {
            // Firestore doesn't easily support whereIn for collection group or complex combined index queries without strict configurations.
            // Reading matching students or filtering in memory ensures high reliability and exact matching.
            QuerySnapshot snap = db.collection("students")
                    .whereEqualTo("isActive", true)
                    .get().get();
            for (QueryDocumentSnapshot doc : snap) {
                Student s = doc.toObject(Student.class);
                s.setStudentId(Long.valueOf(doc.getId()));
                
                boolean deptMatches = departmentValues == null || departmentValues.isEmpty() || 
                                     (s.getDepartment() != null && departmentValues.contains(s.getDepartment().trim().toUpperCase()));
                boolean yearMatches = academicYear == null || academicYear.equals(s.getGraduationYear());
                
                if (deptMatches && yearMatches) {
                    results.add(s);
                }
            }
        } catch (Exception ignored) {}

        // Memory-based pagination
        int start = (int) pageable.getOffset();
        int end = Math.min((start + pageable.getPageSize()), results.size());
        List<Student> subList = (start <= results.size()) ? results.subList(start, end) : Collections.emptyList();
        return new PageImpl<>(subList, pageable, results.size());
    }
}