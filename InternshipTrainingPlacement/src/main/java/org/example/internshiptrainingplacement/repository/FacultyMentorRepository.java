package org.example.internshiptrainingplacement.repository;

import com.google.cloud.firestore.*;
import org.example.internshiptrainingplacement.config.FirestoreConfig.FirestoreIdGenerator;
import org.example.internshiptrainingplacement.entity.ClassSection;
import org.example.internshiptrainingplacement.entity.FacultyMentor;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@Repository
public class FacultyMentorRepository {

    private final Firestore db;
    private final FirestoreIdGenerator idGenerator;

    public FacultyMentorRepository(Firestore db, FirestoreIdGenerator idGenerator) {
        this.db = db;
        this.idGenerator = idGenerator;
    }

    public List<FacultyMentor> findAll() {
        List<FacultyMentor> list = new ArrayList<>();
        try {
            QuerySnapshot snap = db.collection("mentors").get().get();
            for (QueryDocumentSnapshot doc : snap) {
                FacultyMentor m = doc.toObject(FacultyMentor.class);
                m.setMentorId(Long.valueOf(doc.getId()));
                list.add(m);
            }
        } catch (Exception ignored) {}
        return list;
    }

    public Optional<FacultyMentor> findById(Long id) {
        if (id == null) return Optional.empty();
        try {
            DocumentSnapshot doc = db.collection("mentors").document(String.valueOf(id)).get().get();
            if (doc.exists()) {
                FacultyMentor m = doc.toObject(FacultyMentor.class);
                m.setMentorId(Long.valueOf(doc.getId()));
                return Optional.of(m);
            }
        } catch (Exception ignored) {}
        return Optional.empty();
    }

    public Optional<FacultyMentor> findByEmailIgnoreCase(String email) {
        if (email == null) return Optional.empty();
        try {
            QuerySnapshot snap = db.collection("mentors").get().get();
            for (QueryDocumentSnapshot doc : snap) {
                String mEmail = doc.getString("email");
                if (mEmail != null && mEmail.equalsIgnoreCase(email)) {
                    FacultyMentor m = doc.toObject(FacultyMentor.class);
                    m.setMentorId(Long.valueOf(doc.getId()));
                    return Optional.of(m);
                }
            }
        } catch (Exception ignored) {}
        return Optional.empty();
    }

    public Optional<FacultyMentor> findByEmailIgnoreCaseAndIsActiveTrue(String email) {
        return findByEmailIgnoreCase(email).filter(FacultyMentor::getIsActive);
    }

    public List<FacultyMentor> findAllByDepartmentIgnoreCaseAndIsActiveTrue(String department) {
        List<FacultyMentor> list = new ArrayList<>();
        if (department == null) return list;
        try {
            QuerySnapshot snap = db.collection("mentors")
                    .whereEqualTo("isActive", true)
                    .get().get();
            for (QueryDocumentSnapshot doc : snap) {
                String dept = doc.getString("department");
                if (dept != null && dept.equalsIgnoreCase(department)) {
                    FacultyMentor m = doc.toObject(FacultyMentor.class);
                    m.setMentorId(Long.valueOf(doc.getId()));
                    list.add(m);
                }
            }
        } catch (Exception ignored) {}
        return list;
    }

    public List<FacultyMentor> findAllActiveByDepartmentIn(Set<String> departments) {
        List<FacultyMentor> list = new ArrayList<>();
        if (departments == null || departments.isEmpty()) return list;
        try {
            // Normalize inputs to uppercase
            List<String> upperDepts = new ArrayList<>();
            for (String d : departments) {
                if (d != null) upperDepts.add(d.trim().toUpperCase());
            }
            QuerySnapshot snap = db.collection("mentors")
                    .whereEqualTo("isActive", true)
                    .get().get();
            for (QueryDocumentSnapshot doc : snap) {
                String dept = doc.getString("department");
                if (dept != null && upperDepts.contains(dept.trim().toUpperCase())) {
                    FacultyMentor m = doc.toObject(FacultyMentor.class);
                    m.setMentorId(Long.valueOf(doc.getId()));
                    list.add(m);
                }
            }
        } catch (Exception ignored) {}
        return list;
    }

    public Optional<FacultyMentor> findByClassSection(ClassSection classSection) {
        if (classSection == null || classSection.getId() == null) return Optional.empty();
        try {
            QuerySnapshot snap = db.collection("mentors")
                    .whereEqualTo("classSectionId", classSection.getId())
                    .limit(1)
                    .get().get();
            if (!snap.isEmpty()) {
                DocumentSnapshot doc = snap.getDocuments().get(0);
                FacultyMentor m = doc.toObject(FacultyMentor.class);
                m.setMentorId(Long.valueOf(doc.getId()));
                return Optional.of(m);
            }
        } catch (Exception ignored) {}
        return Optional.empty();
    }

    public FacultyMentor save(FacultyMentor mentor) {
        if (mentor == null) return null;
        if (mentor.getMentorId() == null) {
            // Uniqueness validation (email)
            if (mentor.getEmail() != null && findByEmailIgnoreCase(mentor.getEmail()).isPresent()) {
                throw new IllegalArgumentException("Faculty Mentor email already registered!");
            }
            mentor.setMentorId(idGenerator.getNextId("mentors"));
        }
        db.collection("mentors").document(String.valueOf(mentor.getMentorId())).set(mentor);
        return mentor;
    }

    public void delete(FacultyMentor mentor) {
        if (mentor != null && mentor.getMentorId() != null) {
            deleteById(mentor.getMentorId());
        }
    }

    public void deleteById(Long id) {
        if (id == null) return;
        db.collection("mentors").document(String.valueOf(id)).delete();
    }
}
