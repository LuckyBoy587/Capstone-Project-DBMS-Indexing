package org.example.internshiptrainingplacement.repository;

import com.google.cloud.firestore.*;
import org.example.internshiptrainingplacement.config.FirestoreConfig.FirestoreIdGenerator;
import org.example.internshiptrainingplacement.entity.AcademicSemesterRecord;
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

    private void populateParentIds(AcademicSubjectRecord sub, DocumentReference docRef) {
        if (sub == null || docRef == null) return;
        try {
            DocumentReference semesterRef = docRef.getParent().getParent();
            if (semesterRef != null) {
                sub.setSemesterRecordId(Long.valueOf(semesterRef.getId()));
                
                DocumentReference studentRef = semesterRef.getParent().getParent();
                if (studentRef != null) {
                    if (sub.getSemesterRecord() == null) {
                        sub.setSemesterRecord(new AcademicSemesterRecord());
                    }
                    sub.getSemesterRecord().setStudentId(Long.valueOf(studentRef.getId()));
                    sub.getSemesterRecord().setSemesterRecordId(Long.valueOf(semesterRef.getId()));
                }
            }
        } catch (Exception e) {
            System.err.println("Error in populateParentIds: " + e.getMessage());
            e.printStackTrace();
        }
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
                populateParentIds(sub, doc.getReference());
                return Optional.of(sub);
            }
        } catch (Exception e) {
            // In-memory fallback
            try {
                QuerySnapshot snap = db.collectionGroup("subjects").get().get();
                for (QueryDocumentSnapshot doc : snap) {
                    Long docId = null;
                    try {
                        docId = doc.getLong("subjectRecordId");
                    } catch (Exception ignored) {}
                    if (id.equals(docId) || id.toString().equals(doc.getId())) {
                        AcademicSubjectRecord sub = doc.toObject(AcademicSubjectRecord.class);
                        sub.setSubjectRecordId(Long.valueOf(doc.getId()));
                        populateParentIds(sub, doc.getReference());
                        return Optional.of(sub);
                    }
                }
            } catch (Exception ignored) {}
        }
        return Optional.empty();
    }

    public List<AcademicSubjectRecord> findBySemesterRecordSemesterRecordIdOrderBySubjectCodeAsc(Long semesterRecordId) {
        return findBySemesterRecordSemesterRecordIdOrderBySubjectCodeAsc(null, semesterRecordId);
    }

    public List<AcademicSubjectRecord> findBySemesterRecordSemesterRecordIdOrderBySubjectCodeAsc(Long studentId, Long semesterRecordId) {
        List<AcademicSubjectRecord> list = new ArrayList<>();
        if (semesterRecordId == null) return list;
        try {
            QuerySnapshot snap;
            if (studentId != null) {
                snap = db.collection("students").document(String.valueOf(studentId))
                        .collection("semesters").document(String.valueOf(semesterRecordId))
                        .collection("subjects")
                        .get().get();
            } else {
                try {
                    snap = db.collectionGroup("subjects")
                            .whereEqualTo("semesterRecordId", semesterRecordId)
                            .get().get();
                } catch (Exception e) {
                    // Fallback to fetch all subjects and filter in memory
                    snap = db.collectionGroup("subjects").get().get();
                    List<QueryDocumentSnapshot> filtered = new ArrayList<>();
                    for (QueryDocumentSnapshot doc : snap) {
                        Long semId = doc.getLong("semesterRecordId");
                        if (semesterRecordId.equals(semId)) {
                            filtered.add(doc);
                        }
                    }
                    for (QueryDocumentSnapshot doc : filtered) {
                        AcademicSubjectRecord sub = doc.toObject(AcademicSubjectRecord.class);
                        sub.setSubjectRecordId(Long.valueOf(doc.getId()));
                        populateParentIds(sub, doc.getReference());
                        list.add(sub);
                    }
                    list.sort((s1, s2) -> {
                        String c1 = s1.getSubjectCode() != null ? s1.getSubjectCode() : "";
                        String c2 = s2.getSubjectCode() != null ? s2.getSubjectCode() : "";
                        return c1.compareTo(c2);
                    });
                    return list;
                }
            }
            for (QueryDocumentSnapshot doc : snap) {
                AcademicSubjectRecord sub = doc.toObject(AcademicSubjectRecord.class);
                sub.setSubjectRecordId(Long.valueOf(doc.getId()));
                populateParentIds(sub, doc.getReference());
                list.add(sub);
            }
            list.sort((s1, s2) -> {
                String c1 = s1.getSubjectCode() != null ? s1.getSubjectCode() : "";
                String c2 = s2.getSubjectCode() != null ? s2.getSubjectCode() : "";
                return c1.compareTo(c2);
            });
        } catch (Exception e) {
            System.err.println("Error executing findBySemesterRecordSemesterRecordIdOrderBySubjectCodeAsc: " + e.getMessage());
            e.printStackTrace();
        }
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
                populateParentIds(sub, doc.getReference());
                return Optional.of(sub);
            }
        } catch (Exception e) {
            // In-memory fallback
            try {
                QuerySnapshot snap = db.collectionGroup("subjects").get().get();
                for (QueryDocumentSnapshot doc : snap) {
                    Long semId = doc.getLong("semesterRecordId");
                    String code = doc.getString("subjectCode");
                    if (semesterRecordId.equals(semId) && subjectCode.equalsIgnoreCase(code)) {
                        AcademicSubjectRecord sub = doc.toObject(AcademicSubjectRecord.class);
                        sub.setSubjectRecordId(Long.valueOf(doc.getId()));
                        populateParentIds(sub, doc.getReference());
                        return Optional.of(sub);
                    }
                }
            } catch (Exception ignored) {}
        }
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
                    populateParentIds(sub, doc.getReference());
                    return Optional.of(sub);
                }
            }
        } catch (Exception e) {
            // In-memory fallback
            try {
                QuerySnapshot snap = db.collectionGroup("subjects").get().get();
                for (QueryDocumentSnapshot doc : snap) {
                    Long semId = doc.getLong("semesterRecordId");
                    String code = doc.getString("subjectCode");
                    if (semesterRecordId.equals(semId) && subjectCode.equalsIgnoreCase(code)) {
                        AcademicSubjectRecord sub = doc.toObject(AcademicSubjectRecord.class);
                        sub.setSubjectRecordId(Long.valueOf(doc.getId()));
                        populateParentIds(sub, doc.getReference());
                        return Optional.of(sub);
                    }
                }
            } catch (Exception ignored) {}
        }
        return Optional.empty();
    }

    public void deleteBySemesterRecordSemesterRecordId(Long semesterRecordId) {
        deleteBySemesterRecordSemesterRecordId(null, semesterRecordId);
    }

    public void deleteBySemesterRecordSemesterRecordId(Long studentId, Long semesterRecordId) {
        if (semesterRecordId == null) return;
        try {
            QuerySnapshot snap;
            if (studentId != null) {
                snap = db.collection("students").document(String.valueOf(studentId))
                        .collection("semesters").document(String.valueOf(semesterRecordId))
                        .collection("subjects")
                        .get().get();
            } else {
                snap = db.collectionGroup("subjects")
                        .whereEqualTo("semesterRecordId", semesterRecordId)
                        .get().get();
            }
            for (QueryDocumentSnapshot doc : snap) {
                doc.getReference().delete().get();
            }
        } catch (Exception e) {
            System.err.println("Error executing deleteBySemesterRecordSemesterRecordId: " + e.getMessage());
            e.printStackTrace();
        }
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
        
        Long studentId = null;
        if (subject.getSemesterRecord() != null) {
            studentId = subject.getSemesterRecord().getStudentId();
        }
        
        if (studentId != null) {
            try {
                db.collection("students").document(String.valueOf(studentId))
                        .collection("semesters").document(String.valueOf(subject.getSemesterRecordId()))
                        .collection("subjects").document(String.valueOf(subject.getSubjectRecordId())).set(subject).get();
            } catch (Exception ignored) {}
        } else {
            try {
                QuerySnapshot snap = db.collectionGroup("semesters")
                        .whereEqualTo("semesterRecordId", subject.getSemesterRecordId())
                        .limit(1)
                        .get().get();
                if (!snap.isEmpty()) {
                    DocumentReference semRef = snap.getDocuments().get(0).getReference();
                    semRef.collection("subjects").document(String.valueOf(subject.getSubjectRecordId())).set(subject).get();
                }
            } catch (Exception ignored) {}
        }
        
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
