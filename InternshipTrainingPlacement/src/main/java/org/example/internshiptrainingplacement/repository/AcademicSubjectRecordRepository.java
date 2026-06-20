package org.example.internshiptrainingplacement.repository;

import com.google.cloud.firestore.*;
import org.example.internshiptrainingplacement.config.FirestoreConfig.FirestoreIdGenerator;
import org.example.internshiptrainingplacement.entity.AcademicSubjectRecord;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Repository
public class AcademicSubjectRecordRepository {

    private final Firestore db;
    private final FirestoreIdGenerator idGenerator;

    public AcademicSubjectRecordRepository(Firestore db, FirestoreIdGenerator idGenerator) {
        this.db = db;
        this.idGenerator = idGenerator;
    }

    public Optional<AcademicSubjectRecord> findById(Long id) {
        if (id == null) return Optional.empty();
        try {
            QuerySnapshot snap = db.collectionGroup("subjects")
                    .whereEqualTo("subjectRecordId", id)
                    .limit(1)
                    .get().get();
            if (!snap.isEmpty()) {
                DocumentSnapshot doc = snap.getDocuments().get(0);
                AcademicSubjectRecord sub = doc.toObject(AcademicSubjectRecord.class);
                sub.setSubjectRecordId(Long.valueOf(doc.getId()));
                return Optional.of(sub);
            }
        } catch (Exception ignored) {}
        return Optional.empty();
    }

    public List<AcademicSubjectRecord> findBySemesterRecordSemesterRecordIdOrderBySubjectCodeAsc(Long semesterRecordId) {
        List<AcademicSubjectRecord> list = new ArrayList<>();
        if (semesterRecordId == null) return list;
        try {
            QuerySnapshot snap = db.collectionGroup("subjects")
                    .whereEqualTo("semesterRecordId", semesterRecordId)
                    .get().get();
            for (QueryDocumentSnapshot doc : snap) {
                AcademicSubjectRecord sub = doc.toObject(AcademicSubjectRecord.class);
                sub.setSubjectRecordId(Long.valueOf(doc.getId()));
                list.add(sub);
            }
            list.sort((s1, s2) -> {
                String c1 = s1.getSubjectCode() != null ? s1.getSubjectCode() : "";
                String c2 = s2.getSubjectCode() != null ? s2.getSubjectCode() : "";
                return c1.compareTo(c2);
            });
        } catch (Exception ignored) {}
        return list;
    }

    public Optional<AcademicSubjectRecord> findBySemesterRecordSemesterRecordIdAndSubjectCode(Long semesterRecordId, String subjectCode) {
        if (semesterRecordId == null || subjectCode == null) return Optional.empty();
        try {
            QuerySnapshot snap = db.collectionGroup("subjects")
                    .whereEqualTo("semesterRecordId", semesterRecordId)
                    .whereEqualTo("subjectCode", subjectCode)
                    .limit(1)
                    .get().get();
            if (!snap.isEmpty()) {
                DocumentSnapshot doc = snap.getDocuments().get(0);
                AcademicSubjectRecord sub = doc.toObject(AcademicSubjectRecord.class);
                sub.setSubjectRecordId(Long.valueOf(doc.getId()));
                return Optional.of(sub);
            }
        } catch (Exception ignored) {}
        return Optional.empty();
    }

    public Optional<AcademicSubjectRecord> findBySemesterRecordSemesterRecordIdAndSubjectCodeIgnoreCase(Long semesterRecordId, String subjectCode) {
        if (semesterRecordId == null || subjectCode == null) return Optional.empty();
        try {
            QuerySnapshot snap = db.collectionGroup("subjects")
                    .whereEqualTo("semesterRecordId", semesterRecordId)
                    .get().get();
            for (QueryDocumentSnapshot doc : snap) {
                String code = doc.getString("subjectCode");
                if (code != null && code.equalsIgnoreCase(subjectCode)) {
                    AcademicSubjectRecord sub = doc.toObject(AcademicSubjectRecord.class);
                    sub.setSubjectRecordId(Long.valueOf(doc.getId()));
                    return Optional.of(sub);
                }
            }
        } catch (Exception ignored) {}
        return Optional.empty();
    }

    public void deleteBySemesterRecordSemesterRecordId(Long semesterRecordId) {
        if (semesterRecordId == null) return;
        try {
            QuerySnapshot snap = db.collectionGroup("subjects")
                    .whereEqualTo("semesterRecordId", semesterRecordId)
                    .get().get();
            for (QueryDocumentSnapshot doc : snap) {
                doc.getReference().delete();
            }
        } catch (Exception ignored) {}
    }

    public void deleteAll(Iterable<AcademicSubjectRecord> subjects) {
        if (subjects == null) return;
        for (AcademicSubjectRecord s : subjects) {
            delete(s);
        }
    }

    public AcademicSubjectRecord save(AcademicSubjectRecord subject) {
        if (subject == null) return null;
        if (subject.getSemesterRecordId() == null && subject.getSemesterRecord() != null) {
            subject.setSemesterRecordId(subject.getSemesterRecord().getSemesterRecordId());
        }
        if (subject.getSemesterRecordId() == null) return subject;
        if (subject.getSubjectRecordId() == null) {
            subject.setSubjectRecordId(idGenerator.getNextId("subjects"));
        }
        
        try {
            QuerySnapshot snap = db.collectionGroup("semesters")
                    .whereEqualTo("semesterRecordId", subject.getSemesterRecordId())
                    .limit(1)
                    .get().get();
            if (!snap.isEmpty()) {
                DocumentReference semRef = snap.getDocuments().get(0).getReference();
                semRef.collection("subjects").document(String.valueOf(subject.getSubjectRecordId())).set(subject);
            }
        } catch (Exception ignored) {}
        
        return subject;
    }

    public void delete(AcademicSubjectRecord subject) {
        if (subject == null || subject.getSubjectRecordId() == null) return;
        try {
            QuerySnapshot snap = db.collectionGroup("subjects")
                    .whereEqualTo("subjectRecordId", subject.getSubjectRecordId())
                    .limit(1)
                    .get().get();
            if (!snap.isEmpty()) {
                snap.getDocuments().get(0).getReference().delete();
            }
        } catch (Exception ignored) {}
    }
}
