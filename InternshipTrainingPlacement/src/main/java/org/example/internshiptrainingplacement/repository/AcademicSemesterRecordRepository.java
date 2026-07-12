package org.example.internshiptrainingplacement.repository;

import com.google.cloud.firestore.*;
import org.example.internshiptrainingplacement.config.FirestoreConfig.FirestoreIdGenerator;
import org.example.internshiptrainingplacement.entity.AcademicSemesterRecord;
import org.springframework.stereotype.Repository;

import java.util.*;

@Repository
public class AcademicSemesterRecordRepository {

    private final Firestore db;
    private final FirestoreIdGenerator idGenerator;

    public AcademicSemesterRecordRepository(Firestore db, FirestoreIdGenerator idGenerator) {
        this.db = db;
        this.idGenerator = idGenerator;
    }

    public Optional<AcademicSemesterRecord> findById(Long id) {
        // Collect by checking all student subcollections (Collection Group Query)
        if (id == null) return Optional.empty();
        try {
            QuerySnapshot snap = db.collectionGroup("semesters")
                    .whereEqualTo("semesterRecordId", id)
                    .limit(1)
                    .get().get();
            if (!snap.isEmpty()) {
                DocumentSnapshot doc = snap.getDocuments().get(0);
                AcademicSemesterRecord r = doc.toObject(AcademicSemesterRecord.class);
                r.setSemesterRecordId(Long.valueOf(doc.getId()));
                try {
                    String parentStudentIdStr = doc.getReference().getParent().getParent().getId();
                    r.setStudentId(Long.valueOf(parentStudentIdStr));
                } catch (Exception ignored) {}
                return Optional.of(r);
            }
        } catch (Exception e) {
            // In-memory fallback if index is not created yet
            try {
                QuerySnapshot snap = db.collectionGroup("semesters").get().get();
                for (QueryDocumentSnapshot doc : snap) {
                    Long semId = doc.getLong("semesterRecordId");
                    if (id.equals(semId) || id.toString().equals(doc.getId())) {
                        AcademicSemesterRecord r = doc.toObject(AcademicSemesterRecord.class);
                        r.setSemesterRecordId(Long.valueOf(doc.getId()));
                        try {
                            String parentStudentIdStr = doc.getReference().getParent().getParent().getId();
                            r.setStudentId(Long.valueOf(parentStudentIdStr));
                        } catch (Exception ignored) {}
                        return Optional.of(r);
                    }
                }
            } catch (Exception ignored) {}
        }
        return Optional.empty();
    }

    public Optional<AcademicSemesterRecord> findByStudentStudentIdAndSemesterNoAndAcademicYear(
            Long studentId, Integer semesterNo, Integer academicYear) {
        if (studentId == null || semesterNo == null || academicYear == null) return Optional.empty();
        try {
            QuerySnapshot snap = db.collection("students").document(String.valueOf(studentId))
                    .collection("semesters")
                    .whereEqualTo("semesterNo", semesterNo)
                    .whereEqualTo("academicYear", academicYear)
                    .limit(1)
                    .get().get();
            if (!snap.isEmpty()) {
                DocumentSnapshot doc = snap.getDocuments().get(0);
                AcademicSemesterRecord r = doc.toObject(AcademicSemesterRecord.class);
                r.setSemesterRecordId(Long.valueOf(doc.getId()));
                r.setStudentId(studentId);
                return Optional.of(r);
            }
        } catch (Exception ignored) {}
        return Optional.empty();
    }

    public List<AcademicSemesterRecord> findByStudentStudentIdOrderByAcademicYearDescSemesterNoDesc(Long studentId) {
        List<AcademicSemesterRecord> list = new ArrayList<>();
        if (studentId == null) return list;
        try {
            QuerySnapshot snap = db.collection("students").document(String.valueOf(studentId))
                    .collection("semesters")
                    .get().get();
            for (QueryDocumentSnapshot doc : snap) {
                AcademicSemesterRecord r = doc.toObject(AcademicSemesterRecord.class);
                r.setSemesterRecordId(Long.valueOf(doc.getId()));
                r.setStudentId(studentId);
                list.add(r);
            }
            list.sort((r1, r2) -> {
                int y = Integer.compare(r2.getAcademicYear() != null ? r2.getAcademicYear() : 0,
                                         r1.getAcademicYear() != null ? r1.getAcademicYear() : 0);
                if (y != 0) return y;
                return Integer.compare(r2.getSemesterNo() != null ? r2.getSemesterNo() : 0,
                                       r1.getSemesterNo() != null ? r1.getSemesterNo() : 0);
            });
        } catch (Exception ignored) {}
        return list;
    }

    public List<AcademicSemesterRecord> findByStudentStudentIdAndStatusInOrderByAcademicYearDescSemesterNoDesc(
            Long studentId, Collection<String> statuses) {
        List<AcademicSemesterRecord> list = new ArrayList<>();
        if (studentId == null || statuses == null || statuses.isEmpty()) return list;
        try {
            QuerySnapshot snap = db.collection("students").document(String.valueOf(studentId))
                    .collection("semesters")
                    .whereIn("status", new ArrayList<>(statuses))
                    .get().get();
            for (QueryDocumentSnapshot doc : snap) {
                AcademicSemesterRecord r = doc.toObject(AcademicSemesterRecord.class);
                r.setSemesterRecordId(Long.valueOf(doc.getId()));
                r.setStudentId(studentId);
                list.add(r);
            }
            list.sort((r1, r2) -> {
                int y = Integer.compare(r2.getAcademicYear() != null ? r2.getAcademicYear() : 0,
                                         r1.getAcademicYear() != null ? r1.getAcademicYear() : 0);
                if (y != 0) return y;
                return Integer.compare(r2.getSemesterNo() != null ? r2.getSemesterNo() : 0,
                                       r1.getSemesterNo() != null ? r1.getSemesterNo() : 0);
            });
        } catch (Exception ignored) {}
        return list;
    }

    public Optional<AcademicSemesterRecord> findByStudentStudentIdAndSemesterNoAndAcademicYearAndStatusIn(
            Long studentId, Integer semesterNo, Integer academicYear, Collection<String> statuses) {
        if (studentId == null || semesterNo == null || academicYear == null || statuses == null || statuses.isEmpty()) {
            return Optional.empty();
        }
        try {
            QuerySnapshot snap = db.collection("students").document(String.valueOf(studentId))
                    .collection("semesters")
                    .whereEqualTo("semesterNo", semesterNo)
                    .whereEqualTo("academicYear", academicYear)
                    .whereIn("status", new ArrayList<>(statuses))
                    .limit(1)
                    .get().get();
            if (!snap.isEmpty()) {
                DocumentSnapshot doc = snap.getDocuments().get(0);
                AcademicSemesterRecord r = doc.toObject(AcademicSemesterRecord.class);
                r.setSemesterRecordId(Long.valueOf(doc.getId()));
                r.setStudentId(studentId);
                return Optional.of(r);
            }
        } catch (Exception ignored) {}
        return Optional.empty();
    }

    public Optional<AcademicSemesterRecord> findTopByStudentStudentIdAndSemesterNoAndStatusInOrderByAcademicYearDescSemesterRecordIdDesc(
            Long studentId, Integer semesterNo, Collection<String> statuses) {
        if (studentId == null || semesterNo == null || statuses == null || statuses.isEmpty()) return Optional.empty();
        try {
            // Find all matching in semesters subcollection and sort in memory
            QuerySnapshot snap = db.collection("students").document(String.valueOf(studentId))
                    .collection("semesters")
                    .whereEqualTo("semesterNo", semesterNo)
                    .whereIn("status", new ArrayList<>(statuses))
                    .get().get();
            List<AcademicSemesterRecord> matches = new ArrayList<>();
            for (QueryDocumentSnapshot doc : snap) {
                AcademicSemesterRecord r = doc.toObject(AcademicSemesterRecord.class);
                r.setSemesterRecordId(Long.valueOf(doc.getId()));
                r.setStudentId(studentId);
                matches.add(r);
            }
            if (!matches.isEmpty()) {
                matches.sort((r1, r2) -> {
                    int y = Integer.compare(r2.getAcademicYear() != null ? r2.getAcademicYear() : 0,
                                            r1.getAcademicYear() != null ? r1.getAcademicYear() : 0);
                    if (y != 0) return y;
                    return Long.compare(r2.getSemesterRecordId() != null ? r2.getSemesterRecordId() : 0,
                                        r1.getSemesterRecordId() != null ? r1.getSemesterRecordId() : 0);
                });
                return Optional.of(matches.get(0));
            }
        } catch (Exception ignored) {}
        return Optional.empty();
    }

    public AcademicSemesterRecord save(AcademicSemesterRecord record) {
        if (record == null) return null;
        if (record.getStudentId() == null && record.getStudent() != null) {
            record.setStudentId(record.getStudent().getStudentId());
        }
        if (record.getStudentId() == null) return record;
        if (record.getSemesterRecordId() == null) {
            record.setSemesterRecordId(idGenerator.getNextId("semesters"));
        }
        try {
            db.collection("students").document(String.valueOf(record.getStudentId()))
                    .collection("semesters").document(String.valueOf(record.getSemesterRecordId())).set(record).get();
        } catch (Exception ignored) {}
        return record;
    }

    public void delete(AcademicSemesterRecord record) {
        if (record == null || record.getStudentId() == null || record.getSemesterRecordId() == null) return;
        deleteById(record.getSemesterRecordId());
    }

    public void deleteById(Long id) {
        if (id == null) return;
        // Find document using Collection Group Query
        try {
            QuerySnapshot snap = db.collectionGroup("semesters")
                    .whereEqualTo("semesterRecordId", id)
                    .limit(1)
                    .get().get();
            if (!snap.isEmpty()) {
                DocumentReference ref = snap.getDocuments().get(0).getReference();
                // Cascade delete subjects
                Iterable<DocumentReference> subjects = ref.collection("subjects").listDocuments();
                for (DocumentReference sub : subjects) {
                    sub.delete();
                }
                // Cascade delete auditLogs
                Iterable<DocumentReference> audits = ref.collection("auditLogs").listDocuments();
                for (DocumentReference aud : audits) {
                    aud.delete();
                }
                ref.delete();
            }
        } catch (Exception ignored) {}
    }
}
