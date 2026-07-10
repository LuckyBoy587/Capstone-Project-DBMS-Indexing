package org.example.internshiptrainingplacement.repository;

import com.google.cloud.firestore.*;
import org.example.internshiptrainingplacement.config.FirestoreConfig.FirestoreIdGenerator;
import org.example.internshiptrainingplacement.entity.DriveRound;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Repository
public class DriveRoundRepository {

    private final Firestore db;
    private final FirestoreIdGenerator idGenerator;

    public DriveRoundRepository(Firestore db, FirestoreIdGenerator idGenerator) {
        this.db = db;
        this.idGenerator = idGenerator;
    }

    public Optional<DriveRound> findById(Long id) {
        // Since we don't have driveId here directly, we can use a Collection Group query
        // to find the round by its ID across all drive rounds subcollections!
        if (id == null) return Optional.empty();
        try {
            QuerySnapshot snap = db.collectionGroup("rounds")
                    .whereEqualTo("roundId", id)
                    .limit(1)
                    .get().get();
            if (!snap.isEmpty()) {
                DocumentSnapshot doc = snap.getDocuments().get(0);
                DriveRound r = doc.toObject(DriveRound.class);
                r.setRoundId(Long.valueOf(doc.getId()));
                return Optional.of(r);
            }
        } catch (Exception ignored) {}
        return Optional.empty();
    }

    public List<DriveRound> findByDriveDriveIdOrderByRoundOrderAsc(Long driveId) {
        List<DriveRound> list = new ArrayList<>();
        if (driveId == null) return list;
        try {
            QuerySnapshot snap = db.collection("placementDrives").document(String.valueOf(driveId))
                    .collection("rounds")
                    .orderBy("roundOrder", Query.Direction.ASCENDING)
                    .get().get();
            for (QueryDocumentSnapshot doc : snap) {
                DriveRound r = doc.toObject(DriveRound.class);
                r.setRoundId(Long.valueOf(doc.getId()));
                list.add(r);
            }
        } catch (Exception ignored) {}
        return list;
    }

    public long countByDriveDriveId(Long driveId) {
        if (driveId == null) return 0;
        try {
            AggregateQuerySnapshot snap = db.collection("placementDrives").document(String.valueOf(driveId))
                    .collection("rounds").count().get().get();
            return snap.getCount();
        } catch (Exception ignored) {}
        return 0;
    }

    public Optional<DriveRound> findByDriveDriveIdAndRoundOrder(Long driveId, Integer roundOrder) {
        if (driveId == null || roundOrder == null) return Optional.empty();
        try {
            QuerySnapshot snap = db.collection("placementDrives").document(String.valueOf(driveId))
                    .collection("rounds")
                    .whereEqualTo("roundOrder", roundOrder)
                    .limit(1)
                    .get().get();
            if (!snap.isEmpty()) {
                DocumentSnapshot doc = snap.getDocuments().get(0);
                DriveRound r = doc.toObject(DriveRound.class);
                r.setRoundId(Long.valueOf(doc.getId()));
                return Optional.of(r);
            }
        } catch (Exception ignored) {}
        return Optional.empty();
    }

    public Optional<DriveRound> findFirstByDriveDriveIdOrderByRoundOrderAsc(Long driveId) {
        if (driveId == null) return Optional.empty();
        try {
            QuerySnapshot snap = db.collection("placementDrives").document(String.valueOf(driveId))
                    .collection("rounds")
                    .orderBy("roundOrder", Query.Direction.ASCENDING)
                    .limit(1)
                    .get().get();
            if (!snap.isEmpty()) {
                DocumentSnapshot doc = snap.getDocuments().get(0);
                DriveRound r = doc.toObject(DriveRound.class);
                r.setRoundId(Long.valueOf(doc.getId()));
                return Optional.of(r);
            }
        } catch (Exception ignored) {}
        return Optional.empty();
    }

    public DriveRound save(DriveRound round) {
        if (round == null || round.getDriveId() == null) return round;
        if (round.getRoundId() == null) {
            round.setRoundId(idGenerator.getNextId("rounds"));
        }
        db.collection("placementDrives").document(String.valueOf(round.getDriveId()))
                .collection("rounds").document(String.valueOf(round.getRoundId())).set(round);
        return round;
    }

    public void delete(DriveRound round) {
        if (round == null || round.getDriveId() == null || round.getRoundId() == null) return;
        db.collection("placementDrives").document(String.valueOf(round.getDriveId()))
                .collection("rounds").document(String.valueOf(round.getRoundId())).delete();
    }
}
