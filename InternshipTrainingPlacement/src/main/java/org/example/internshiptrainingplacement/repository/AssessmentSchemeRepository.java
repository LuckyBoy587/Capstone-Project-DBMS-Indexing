package org.example.internshiptrainingplacement.repository;

import com.google.cloud.firestore.*;
import org.example.internshiptrainingplacement.config.FirestoreConfig.FirestoreIdGenerator;
import org.example.internshiptrainingplacement.entity.AssessmentScheme;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Repository
public class AssessmentSchemeRepository {

    private final Firestore db;
    private final FirestoreIdGenerator idGenerator;

    public AssessmentSchemeRepository(Firestore db, FirestoreIdGenerator idGenerator) {
        this.db = db;
        this.idGenerator = idGenerator;
    }

    public List<AssessmentScheme> findAll() {
        List<AssessmentScheme> list = new ArrayList<>();
        try {
            QuerySnapshot snap = db.collection("assessmentSchemes").get().get();
            for (QueryDocumentSnapshot doc : snap) {
                AssessmentScheme s = doc.toObject(AssessmentScheme.class);
                s.setSchemeId(Long.valueOf(doc.getId()));
                list.add(s);
            }
        } catch (Exception ignored) {}
        return list;
    }

    public Optional<AssessmentScheme> findById(Long id) {
        if (id == null) return Optional.empty();
        try {
            DocumentSnapshot doc = db.collection("assessmentSchemes").document(String.valueOf(id)).get().get();
            if (doc.exists()) {
                AssessmentScheme s = doc.toObject(AssessmentScheme.class);
                s.setSchemeId(Long.valueOf(doc.getId()));
                return Optional.of(s);
            }
        } catch (Exception ignored) {}
        return Optional.empty();
    }

    public Optional<AssessmentScheme> findBySchemeNameIgnoreCaseAndSubjectTypeAndIsActiveTrue(String schemeName, String subjectType) {
        if (schemeName == null || subjectType == null) return Optional.empty();
        try {
            QuerySnapshot snap = db.collection("assessmentSchemes")
                    .whereEqualTo("subjectType", subjectType)
                    .whereEqualTo("isActive", true)
                    .get().get();
            for (QueryDocumentSnapshot doc : snap) {
                String name = doc.getString("schemeName");
                if (name != null && name.equalsIgnoreCase(schemeName)) {
                    AssessmentScheme s = doc.toObject(AssessmentScheme.class);
                    s.setSchemeId(Long.valueOf(doc.getId()));
                    return Optional.of(s);
                }
            }
        } catch (Exception ignored) {}
        return Optional.empty();
    }

    public AssessmentScheme save(AssessmentScheme scheme) {
        if (scheme == null) return null;
        if (scheme.getSchemeId() == null) {
            // Uniqueness validation (schemeName + subjectType)
            if (scheme.getSchemeName() != null && scheme.getSubjectType() != null &&
                findBySchemeNameIgnoreCaseAndSubjectTypeAndIsActiveTrue(scheme.getSchemeName(), scheme.getSubjectType()).isPresent()) {
                throw new IllegalArgumentException("Assessment Scheme already exists!");
            }
            scheme.setSchemeId(idGenerator.getNextId("assessmentSchemes"));
        }
        db.collection("assessmentSchemes").document(String.valueOf(scheme.getSchemeId())).set(scheme);
        return scheme;
    }

    public void delete(AssessmentScheme scheme) {
        if (scheme != null && scheme.getSchemeId() != null) {
            deleteById(scheme.getSchemeId());
        }
    }

    public void deleteById(Long id) {
        if (id == null) return;
        db.collection("assessmentSchemes").document(String.valueOf(id)).delete();
    }
}
