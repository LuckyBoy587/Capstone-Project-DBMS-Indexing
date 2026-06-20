package org.example.internshiptrainingplacement.repository;

import com.google.cloud.firestore.*;
import org.example.internshiptrainingplacement.entity.ClassSection;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public class ClassSectionRepository {

    private final Firestore db;

    public ClassSectionRepository(Firestore db) {
        this.db = db;
    }

    public List<ClassSection> findAll() {
        List<ClassSection> list = new ArrayList<>();
        try {
            QuerySnapshot snap = db.collection("classSections").get().get();
            for (QueryDocumentSnapshot doc : snap) {
                ClassSection cs = doc.toObject(ClassSection.class);
                cs.setId(doc.getId());
                list.add(cs);
            }
        } catch (Exception ignored) {}
        return list;
    }

    public Optional<ClassSection> findById(String id) {
        if (id == null) return Optional.empty();
        try {
            DocumentSnapshot doc = db.collection("classSections").document(id).get().get();
            if (doc.exists()) {
                ClassSection cs = doc.toObject(ClassSection.class);
                cs.setId(doc.getId());
                return Optional.of(cs);
            }
        } catch (Exception ignored) {}
        return Optional.empty();
    }

    public Optional<ClassSection> findByDepartmentAndSectionAndYear(String department, String section, int year) {
        try {
            QuerySnapshot snap = db.collection("classSections")
                    .whereEqualTo("department", department)
                    .whereEqualTo("section", section)
                    .whereEqualTo("year", year)
                    .limit(1)
                    .get().get();
            if (!snap.isEmpty()) {
                DocumentSnapshot doc = snap.getDocuments().get(0);
                ClassSection cs = doc.toObject(ClassSection.class);
                cs.setId(doc.getId());
                return Optional.of(cs);
            }
        } catch (Exception ignored) {}
        return Optional.empty();
    }

    public ClassSection save(ClassSection cs) {
        if (cs == null) return null;
        if (cs.getId() == null) {
            // Check uniqueness (uq_class_section constraint)
            if (findByDepartmentAndSectionAndYear(cs.getDepartment(), cs.getSection(), cs.getYear()).isPresent()) {
                throw new IllegalArgumentException("Class Section already exists!");
            }
            cs.setId(UUID.randomUUID().toString()); // Use UUID string for section IDs as per SQL
        }
        db.collection("classSections").document(cs.getId()).set(cs);
        return cs;
    }

    public void delete(ClassSection cs) {
        if (cs != null && cs.getId() != null) {
            db.collection("classSections").document(cs.getId()).delete();
        }
    }

    public void deleteById(String id) {
        if (id == null) return;
        db.collection("classSections").document(id).delete();
    }
}
