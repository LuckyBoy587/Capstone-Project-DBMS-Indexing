package org.example.internshiptrainingplacement.repository;

import com.google.cloud.firestore.*;
import org.example.internshiptrainingplacement.config.FirestoreConfig.FirestoreIdGenerator;
import org.example.internshiptrainingplacement.entity.Application;
import org.example.internshiptrainingplacement.entity.Company;
import org.example.internshiptrainingplacement.entity.PlacementDrive;
import org.example.internshiptrainingplacement.entity.Student;
import org.springframework.context.annotation.Lazy;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

@Repository
public class ApplicationRepository {

    private final Firestore db;
    private final FirestoreIdGenerator idGenerator;
    private final StudentRepository studentRepository;
    private final CompanyRepository companyRepository;
    private final PlacementDriveRepository placementDriveRepository;

    public ApplicationRepository(Firestore db,
                                 FirestoreIdGenerator idGenerator,
                                 StudentRepository studentRepository,
                                 CompanyRepository companyRepository,
                                 @Lazy PlacementDriveRepository placementDriveRepository) {
        this.db = db;
        this.idGenerator = idGenerator;
        this.studentRepository = studentRepository;
        this.companyRepository = companyRepository;
        this.placementDriveRepository = placementDriveRepository;
    }

    public List<Application> findAll() {
        List<Application> list = new ArrayList<>();
        try {
            QuerySnapshot snap = db.collection("applications").get().get();
            for (QueryDocumentSnapshot doc : snap) {
                Application app = doc.toObject(Application.class);
                app.setApplicationId(Long.valueOf(doc.getId()));
                list.add(hydrate(app));
            }
        } catch (Exception ignored) {}
        return list;
    }

    public List<Application> findAllById(Iterable<Long> ids) {
        List<Application> list = new ArrayList<>();
        if (ids == null) return list;
        for (Long id : ids) {
            findById(id).ifPresent(list::add);
        }
        return list;
    }

    public Optional<Application> findById(Long id) {
        if (id == null) return Optional.empty();
        try {
            DocumentSnapshot doc = db.collection("applications").document(String.valueOf(id)).get().get();
            if (doc.exists()) {
                Application app = doc.toObject(Application.class);
                app.setApplicationId(Long.valueOf(doc.getId()));
                return Optional.of(hydrate(app));
            }
        } catch (Exception ignored) {}
        return Optional.empty();
    }

    public Page<Application> findByStudentStudentId(Long studentId, Pageable pageable) {
        List<Application> list = new ArrayList<>();
        if (studentId != null) {
            try {
                QuerySnapshot snap = db.collection("applications")
                        .whereEqualTo("studentId", studentId)
                        .get().get();
                for (QueryDocumentSnapshot doc : snap) {
                    Application app = doc.toObject(Application.class);
                    app.setApplicationId(Long.valueOf(doc.getId()));
                    list.add(hydrate(app));
                }
            } catch (Exception ignored) {}
        }
        int start = (int) pageable.getOffset();
        int end = Math.min((start + pageable.getPageSize()), list.size());
        List<Application> subList = (start <= list.size()) ? list.subList(start, end) : Collections.emptyList();
        return new PageImpl<>(subList, pageable, list.size());
    }

    public Page<Application> findByPlacementDriveDriveId(Long driveId, Pageable pageable) {
        List<Application> list = new ArrayList<>();
        if (driveId != null) {
            try {
                QuerySnapshot snap = db.collection("applications")
                        .whereEqualTo("driveId", driveId)
                        .get().get();
                for (QueryDocumentSnapshot doc : snap) {
                    Application app = doc.toObject(Application.class);
                    app.setApplicationId(Long.valueOf(doc.getId()));
                    list.add(hydrate(app));
                }
            } catch (Exception ignored) {}
        }
        int start = (int) pageable.getOffset();
        int end = Math.min((start + pageable.getPageSize()), list.size());
        List<Application> subList = (start <= list.size()) ? list.subList(start, end) : Collections.emptyList();
        return new PageImpl<>(subList, pageable, list.size());
    }

    public List<Application> findByPlacementDriveDriveIdOrderByAppliedAtDesc(Long driveId) {
        List<Application> list = new ArrayList<>();
        if (driveId == null) return list;
        try {
            QuerySnapshot snap = db.collection("applications")
                    .whereEqualTo("driveId", driveId)
                    .orderBy("appliedAt", Query.Direction.DESCENDING)
                    .get().get();
            for (QueryDocumentSnapshot doc : snap) {
                Application app = doc.toObject(Application.class);
                app.setApplicationId(Long.valueOf(doc.getId()));
                list.add(hydrate(app));
            }
        } catch (Exception ignored) {}
        return list;
    }

    public Page<Application> findByPlacementDriveDriveIdAndStatus(Long driveId, String status, Pageable pageable) {
        List<Application> list = new ArrayList<>();
        if (driveId != null && status != null) {
            try {
                QuerySnapshot snap = db.collection("applications")
                        .whereEqualTo("driveId", driveId)
                        .whereEqualTo("status", status)
                        .get().get();
                for (QueryDocumentSnapshot doc : snap) {
                    Application app = doc.toObject(Application.class);
                    app.setApplicationId(Long.valueOf(doc.getId()));
                    list.add(hydrate(app));
                }
            } catch (Exception ignored) {}
        }
        int start = (int) pageable.getOffset();
        int end = Math.min((start + pageable.getPageSize()), list.size());
        List<Application> subList = (start <= list.size()) ? list.subList(start, end) : Collections.emptyList();
        return new PageImpl<>(subList, pageable, list.size());
    }

    public boolean existsByStudentStudentIdAndPlacementDriveDriveId(Long studentId, Long driveId) {
        if (studentId == null || driveId == null) return false;
        try {
            QuerySnapshot snap = db.collection("applications")
                    .whereEqualTo("studentId", studentId)
                    .whereEqualTo("driveId", driveId)
                    .limit(1)
                    .get().get();
            return !snap.isEmpty();
        } catch (Exception ignored) {}
        return false;
    }

    public Optional<Application> findByApplicationIdAndStudentStudentId(Long applicationId, Long studentId) {
        if (applicationId == null || studentId == null) return Optional.empty();
        return findById(applicationId).filter(app -> studentId.equals(app.getStudentId()));
    }

    public long countByStatus(String status) {
        if (status == null) return 0;
        try {
            AggregateQuerySnapshot snap = db.collection("applications")
                    .whereEqualTo("status", status).count().get().get();
            return snap.getCount();
        } catch (Exception ignored) {}
        return 0;
    }

    public long count() {
        try {
            return db.collection("applications").count().get().get().getCount();
        } catch (Exception e) {
            return 0;
        }
    }

    public int bulkRejectPendingForDrive(Long driveId) {
        if (driveId == null) return 0;
        int count = 0;
        try {
            QuerySnapshot snap = db.collection("applications")
                    .whereEqualTo("driveId", driveId)
                    .whereEqualTo("status", "pending_mentor_approval")
                    .get().get();

            WriteBatch batch = db.batch();
            for (QueryDocumentSnapshot doc : snap) {
                batch.update(doc.getReference(), "status", "rejected");
                count++;
            }
            batch.commit().get();
        } catch (Exception ignored) {}
        return count;
    }

    public Application save(Application app) {
        if (app == null) return null;
        if (app.getStudentId() == null && app.getStudent() != null) {
            app.setStudentId(app.getStudent().getStudentId());
        }
        if (app.getCompanyId() == null && app.getCompany() != null) {
            app.setCompanyId(app.getCompany().getCompanyId());
        }
        if (app.getDriveId() == null && app.getPlacementDrive() != null) {
            app.setDriveId(app.getPlacementDrive().getDriveId());
        }
        if (app.getCurrentRoundId() == null && app.getCurrentRound() != null) {
            app.setCurrentRoundId(app.getCurrentRound().getRoundId());
        }
        if (app.getApplicationId() == null) {
            if (app.getStudentId() != null && app.getDriveId() != null &&
                existsByStudentStudentIdAndPlacementDriveDriveId(app.getStudentId(), app.getDriveId())) {
                throw new IllegalArgumentException("Student has already applied to this drive!");
            }
            app.setApplicationId(idGenerator.getNextId("applications"));
        }
        db.collection("applications").document(String.valueOf(app.getApplicationId())).set(app);
        return app;
    }

    public void delete(Application app) {
        if (app != null && app.getApplicationId() != null) {
            deleteById(app.getApplicationId());
        }
    }

    public void deleteById(Long id) {
        if (id == null) return;
        DocumentReference ref = db.collection("applications").document(String.valueOf(id));

        try {
            Iterable<DocumentReference> progresses = ref.collection("roundProgress").listDocuments();
            for (DocumentReference prog : progresses) {
                prog.delete();
            }
        } catch (Exception ignored) {}

        ref.delete();
    }

    // ── Private helpers ───────────────────────────────────────────────────────

    /**
     * Populates the @Exclude reference fields (student, company, placementDrive)
     * that Firestore cannot deserialise automatically because they are not stored
     * in the document — only their scalar ID counterparts are.
     *
     * Called on every Application returned from a read operation so that the
     * service layer can safely call app.getStudent().getFullName() etc.
     */
    private Application hydrate(Application app) {
        if (app == null) return null;

        // Hydrate Student
        if (app.getStudent() == null && app.getStudentId() != null) {
            Student student = studentRepository.findById(app.getStudentId()).orElse(null);
            if (student != null) {
                app.setStudent(student);
            }
        }

        // Hydrate Company
        if (app.getCompany() == null && app.getCompanyId() != null) {
            Company company = companyRepository.findById(app.getCompanyId()).orElse(null);
            if (company != null) {
                app.setCompany(company);
            }
        }

        // Hydrate PlacementDrive (already hydrates its own Company internally)
        if (app.getPlacementDrive() == null && app.getDriveId() != null) {
            PlacementDrive drive = placementDriveRepository.findById(app.getDriveId()).orElse(null);
            if (drive != null) {
                app.setPlacementDrive(drive);
            }
        }

        return app;
    }
}
