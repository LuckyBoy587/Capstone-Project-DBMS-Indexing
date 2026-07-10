package org.example.internshiptrainingplacement.repository;

import com.google.cloud.firestore.*;
import org.example.internshiptrainingplacement.config.FirestoreConfig.FirestoreIdGenerator;
import org.example.internshiptrainingplacement.entity.AcademicMarkAuditLog;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Repository
public class AcademicMarkAuditLogRepository {

    private final Firestore db;
    private final FirestoreIdGenerator idGenerator;

    public AcademicMarkAuditLogRepository(Firestore db, FirestoreIdGenerator idGenerator) {
        this.db = db;
        this.idGenerator = idGenerator;
    }

    public List<AcademicMarkAuditLog> findAll() {
        List<AcademicMarkAuditLog> list = new ArrayList<>();
        try {
            QuerySnapshot snap = db.collectionGroup("auditLogs").get().get();
            for (QueryDocumentSnapshot doc : snap) {
                AcademicMarkAuditLog l = doc.toObject(AcademicMarkAuditLog.class);
                l.setAuditId(Long.valueOf(doc.getId()));
                list.add(l);
            }
        } catch (Exception ignored) {}
        return list;
    }

    public Optional<AcademicMarkAuditLog> findById(Long id) {
        if (id == null) return Optional.empty();
        try {
            QuerySnapshot snap = db.collectionGroup("auditLogs")
                    .whereEqualTo("auditId", id)
                    .limit(1)
                    .get().get();
            if (!snap.isEmpty()) {
                DocumentSnapshot doc = snap.getDocuments().get(0);
                AcademicMarkAuditLog l = doc.toObject(AcademicMarkAuditLog.class);
                l.setAuditId(Long.valueOf(doc.getId()));
                return Optional.of(l);
            }
        } catch (Exception ignored) {}
        return Optional.empty();
    }

    public AcademicMarkAuditLog save(AcademicMarkAuditLog log) {
        if (log == null || log.getSemesterRecordId() == null) return log;
        if (log.getAuditId() == null) {
            log.setAuditId(idGenerator.getNextId("auditLogs"));
        }
        
        // Find parent semester document reference path in students/semesters
        try {
            QuerySnapshot snap = db.collectionGroup("semesters")
                    .whereEqualTo("semesterRecordId", log.getSemesterRecordId())
                    .limit(1)
                    .get().get();
            if (!snap.isEmpty()) {
                DocumentReference semRef = snap.getDocuments().get(0).getReference();
                semRef.collection("auditLogs").document(String.valueOf(log.getAuditId())).set(log);
            }
        } catch (Exception ignored) {}
        
        return log;
    }

    public void delete(AcademicMarkAuditLog log) {
        if (log == null || log.getAuditId() == null) return;
        try {
            QuerySnapshot snap = db.collectionGroup("auditLogs")
                    .whereEqualTo("auditId", log.getAuditId())
                    .limit(1)
                    .get().get();
            if (!snap.isEmpty()) {
                snap.getDocuments().get(0).getReference().delete();
            }
        } catch (Exception ignored) {}
    }
}
