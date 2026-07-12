package org.example.internshiptrainingplacement.repository;

import com.google.cloud.firestore.*;
import org.example.internshiptrainingplacement.config.FirestoreConfig.FirestoreIdGenerator;
import org.example.internshiptrainingplacement.entity.DriveStatus;
import org.example.internshiptrainingplacement.entity.PlacementDrive;
import org.jspecify.annotations.NonNull;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Optional;

@Repository
public class PlacementDriveRepository {

    private final Firestore db;
    private final FirestoreIdGenerator idGenerator;
    private final CompanyRepository companyRepository;

    public PlacementDriveRepository(Firestore db, FirestoreIdGenerator idGenerator, CompanyRepository companyRepository) {
        this.db = db;
        this.idGenerator = idGenerator;
        this.companyRepository = companyRepository;
    }

    public List<PlacementDrive> findAll() {
        List<PlacementDrive> list = new ArrayList<>();
        try {
            QuerySnapshot snap = db.collection("placementDrives").get().get();
            for (QueryDocumentSnapshot doc : snap) {
                PlacementDrive d = doc.toObject(PlacementDrive.class);
                d.setDriveId(Long.valueOf(doc.getId()));
                d.setCompany(companyRepository.findById(d.getCompanyId()).orElse(null));
                list.add(d);
            }
        } catch (Exception ignored) {}
        return list;
    }

    public Page<PlacementDrive> findAll(Pageable pageable) {
        List<PlacementDrive> list = findAll();
        return getPlacementDrives(pageable, list);
    }

    @NonNull
    private Page<PlacementDrive> getPlacementDrives(Pageable pageable, List<PlacementDrive> list) {
        int start = (int) pageable.getOffset();
        int end = Math.min((start + pageable.getPageSize()), list.size());
        List<PlacementDrive> subList = (start <= list.size()) ? list.subList(start, end) : Collections.emptyList();
        return new PageImpl<>(subList, pageable, list.size());
    }

    public Optional<PlacementDrive> findById(Long id) {
        if (id == null) return Optional.empty();
        try {
            DocumentSnapshot doc = db.collection("placementDrives").document(String.valueOf(id)).get().get();
            if (doc.exists()) {
                PlacementDrive d = doc.toObject(PlacementDrive.class);
                d.setDriveId(Long.valueOf(doc.getId()));
                d.setCompany(companyRepository.findById(d.getCompanyId()).orElse(null));
                return Optional.of(d);
            }
        } catch (Exception ignored) {}
        return Optional.empty();
    }

    public Page<PlacementDrive> findByStatus(DriveStatus status, Pageable pageable) {
        List<PlacementDrive> list = new ArrayList<>();
        if (status != null) {
            try {
                QuerySnapshot snap = db.collection("placementDrives")
                        .whereEqualTo("status", status.name())
                        .get().get();
                for (QueryDocumentSnapshot doc : snap) {
                    PlacementDrive d = doc.toObject(PlacementDrive.class);
                    d.setDriveId(Long.valueOf(doc.getId()));
                    d.setCompany(companyRepository.findById(d.getCompanyId()).orElse(null));
                    list.add(d);
                }
            } catch (Exception ignored) {}
        }
        return getPlacementDrives(pageable, list);
    }

    public Page<PlacementDrive> findByCompanyCompanyId(Long companyId, Pageable pageable) {
        List<PlacementDrive> list = new ArrayList<>();
        if (companyId != null) {
            try {
                QuerySnapshot snap = db.collection("placementDrives")
                        .whereEqualTo("companyId", companyId)
                        .get().get();
                for (QueryDocumentSnapshot doc : snap) {
                    PlacementDrive d = doc.toObject(PlacementDrive.class);
                    d.setDriveId(Long.valueOf(doc.getId()));
                    d.setCompany(companyRepository.findById(d.getCompanyId()).orElse(null));
                    list.add(d);
                }
            } catch (Exception ignored) {}
        }
        return getPlacementDrives(pageable, list);
    }

    public Page<PlacementDrive> findActivePublishedDrives(Pageable pageable) {
        List<PlacementDrive> list = new ArrayList<>();
        try {
            QuerySnapshot snap = db.collection("placementDrives")
                    .whereEqualTo("isPublished", true)
                    .whereEqualTo("status", "PUBLISHED")
                    .get().get();
            Date now = new Date();
            for (QueryDocumentSnapshot doc : snap) {
                PlacementDrive d = doc.toObject(PlacementDrive.class);
                d.setDriveId(Long.valueOf(doc.getId()));
                d.setCompany(companyRepository.findById(d.getCompanyId()).orElse(null));
                boolean deadlineOk = d.getApplicationDeadline() == null || 
                        Date.from(d.getApplicationDeadline().atZone(ZoneId.systemDefault()).toInstant()).after(now);
                if (deadlineOk) {
                    list.add(d);
                }
            }
        } catch (Exception ignored) {}

        return getPlacementDrives(pageable, list);
    }

    public List<PlacementDrive> findOpenStudentEligibleDriveCandidates() {
        List<PlacementDrive> eligible = new ArrayList<>();
        try {
            QuerySnapshot snap = db.collection("placementDrives")
                    .whereEqualTo("isPublished", true)
                    .whereEqualTo("status", "PUBLISHED")
                    .get().get();
            Date now = new Date();
            for (QueryDocumentSnapshot doc : snap) {
                PlacementDrive d = doc.toObject(PlacementDrive.class);
                d.setDriveId(Long.valueOf(doc.getId()));
                d.setCompany(companyRepository.findById(d.getCompanyId()).orElse(null));

                boolean deadlineOk = d.getApplicationDeadline() == null || 
                        Date.from(d.getApplicationDeadline().atZone(ZoneId.systemDefault()).toInstant()).after(now);
                
                if (deadlineOk) {
                    AggregateQuerySnapshot roundsCount = db.collection("placementDrives").document(doc.getId())
                            .collection("rounds").count().get().get();
                    if (roundsCount.getCount() == 0) {
                        eligible.add(d);
                    }
                }
            }
        } catch (Exception ignored) {}
        return eligible;
    }

    public long countByStatus(DriveStatus status) {
        if (status == null) return 0;
        try {
            AggregateQuerySnapshot snap = db.collection("placementDrives")
                    .whereEqualTo("status", status.name()).count().get().get();
            return snap.getCount();
        } catch (Exception ignored) {}
        return 0;
    }

    public long count() {
        try {
            return db.collection("placementDrives").count().get().get().getCount();
        } catch (Exception e) {
            return 0;
        }
    }

    public PlacementDrive save(PlacementDrive drive) {
        if (drive == null) return null;
        if (drive.getDriveId() == null) {
            drive.setDriveId(idGenerator.getNextId("placementDrives"));
        }
        db.collection("placementDrives").document(String.valueOf(drive.getDriveId())).set(drive);
        return drive;
    }

    public void delete(PlacementDrive drive) {
        if (drive != null && drive.getDriveId() != null) {
            deleteById(drive.getDriveId());
        }
    }

    public void deleteById(Long id) {
        if (id == null) return;
        DocumentReference ref = db.collection("placementDrives").document(String.valueOf(id));
        
        try {
            Iterable<DocumentReference> rounds = ref.collection("rounds").listDocuments();
            for (DocumentReference round : rounds) {
                round.delete();
            }
        } catch (Exception ignored) {}
        
        ref.delete();
    }
}
