package org.example.internshiptrainingplacement.repository;

import com.google.cloud.firestore.*;
import org.example.internshiptrainingplacement.config.FirestoreConfig.FirestoreIdGenerator;
import org.example.internshiptrainingplacement.entity.ApplicationRoundProgress;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Repository
public class ApplicationRoundProgressRepository {

    private final Firestore db;
    private final FirestoreIdGenerator idGenerator;

    public ApplicationRoundProgressRepository(Firestore db, FirestoreIdGenerator idGenerator) {
        this.db = db;
        this.idGenerator = idGenerator;
    }

    public List<ApplicationRoundProgress> findByApplicationApplicationIdOrderByRoundRoundOrderAscRoundRoundIdAsc(Long applicationId) {
        List<ApplicationRoundProgress> list = new ArrayList<>();
        if (applicationId == null) return list;
        try {
            // Firestore sorting on custom nested objects or multiple fields requires a composite index,
            // but fetching all progress and sorting in memory is extremely robust and avoids strict index limits
            QuerySnapshot snap = db.collection("applications").document(String.valueOf(applicationId))
                    .collection("roundProgress").get().get();
            for (QueryDocumentSnapshot doc : snap) {
                ApplicationRoundProgress p = doc.toObject(ApplicationRoundProgress.class);
                p.setProgressId(Long.valueOf(doc.getId()));
                list.add(p);
            }
            list.sort((p1, p2) -> {
                int o1 = p1.getRound() != null && p1.getRound().getRoundOrder() != null ? p1.getRound().getRoundOrder() : 0;
                int o2 = p2.getRound() != null && p2.getRound().getRoundOrder() != null ? p2.getRound().getRoundOrder() : 0;
                if (o1 != o2) return Integer.compare(o1, o2);
                
                long id1 = p1.getRoundId() != null ? p1.getRoundId() : 0L;
                long id2 = p2.getRoundId() != null ? p2.getRoundId() : 0L;
                return Long.compare(id1, id2);
            });
        } catch (Exception ignored) {}
        return list;
    }

    public Optional<ApplicationRoundProgress> findByApplicationApplicationIdAndRoundRoundId(Long applicationId, Long roundId) {
        if (applicationId == null || roundId == null) return Optional.empty();
        try {
            QuerySnapshot snap = db.collection("applications").document(String.valueOf(applicationId))
                    .collection("roundProgress")
                    .whereEqualTo("roundId", roundId)
                    .limit(1)
                    .get().get();
            if (!snap.isEmpty()) {
                DocumentSnapshot doc = snap.getDocuments().get(0);
                ApplicationRoundProgress p = doc.toObject(ApplicationRoundProgress.class);
                p.setProgressId(Long.valueOf(doc.getId()));
                return Optional.of(p);
            }
        } catch (Exception ignored) {}
        return Optional.empty();
    }

    public boolean existsByApplicationApplicationId(Long applicationId) {
        if (applicationId == null) return false;
        try {
            AggregateQuerySnapshot snap = db.collection("applications").document(String.valueOf(applicationId))
                    .collection("roundProgress").count().get().get();
            return snap.getCount() > 0;
        } catch (Exception ignored) {}
        return false;
    }

    public Optional<ApplicationRoundProgress> findByApplicationApplicationIdAndRoundRoundOrder(Long applicationId, Integer roundOrder) {
        if (applicationId == null || roundOrder == null) return Optional.empty();
        try {
            // Fetch all progress and filter by roundOrder in Java to avoid complex composite subcollection queries
            List<ApplicationRoundProgress> list = findByApplicationApplicationIdOrderByRoundRoundOrderAscRoundRoundIdAsc(applicationId);
            for (ApplicationRoundProgress p : list) {
                if (p.getRound() != null && roundOrder.equals(p.getRound().getRoundOrder())) {
                    return Optional.of(p);
                }
            }
        } catch (Exception ignored) {}
        return Optional.empty();
    }

    public List<ApplicationRoundProgress> findByRoundRoundId(Long roundId) {
        List<ApplicationRoundProgress> list = new ArrayList<>();
        if (roundId == null) return list;
        try {
            // Collection Group Query to search roundProgress across all applications
            QuerySnapshot snap = db.collectionGroup("roundProgress")
                    .whereEqualTo("roundId", roundId)
                    .get().get();
            for (QueryDocumentSnapshot doc : snap) {
                ApplicationRoundProgress p = doc.toObject(ApplicationRoundProgress.class);
                p.setProgressId(Long.valueOf(doc.getId()));
                list.add(p);
            }
        } catch (Exception ignored) {}
        return list;
    }

    public List<ApplicationRoundProgress> findByRoundRoundIdAndStatus(Long roundId, String status) {
        List<ApplicationRoundProgress> list = new ArrayList<>();
        if (roundId == null || status == null) return list;
        try {
            // Collection Group Query
            QuerySnapshot snap = db.collectionGroup("roundProgress")
                    .whereEqualTo("roundId", roundId)
                    .whereEqualTo("status", status)
                    .get().get();
            for (QueryDocumentSnapshot doc : snap) {
                ApplicationRoundProgress p = doc.toObject(ApplicationRoundProgress.class);
                p.setProgressId(Long.valueOf(doc.getId()));
                list.add(p);
            }
        } catch (Exception ignored) {}
        return list;
    }

    public List<ApplicationRoundProgress> findByApplicationIdsAndRoundId(List<Long> applicationIds, Long roundId) {
        List<ApplicationRoundProgress> list = new ArrayList<>();
        if (applicationIds == null || applicationIds.isEmpty() || roundId == null) return list;
        for (Long appId : applicationIds) {
            findByApplicationApplicationIdAndRoundRoundId(appId, roundId).ifPresent(list::add);
        }
        return list;
    }

    public ApplicationRoundProgress save(ApplicationRoundProgress progress) {
        if (progress == null || progress.getApplicationId() == null) return progress;
        if (progress.getProgressId() == null) {
            progress.setProgressId(idGenerator.getNextId("roundProgress"));
        }
        db.collection("applications").document(String.valueOf(progress.getApplicationId()))
                .collection("roundProgress").document(String.valueOf(progress.getProgressId())).set(progress);
        return progress;
    }

    public void delete(ApplicationRoundProgress progress) {
        if (progress == null || progress.getApplicationId() == null || progress.getProgressId() == null) return;
        db.collection("applications").document(String.valueOf(progress.getApplicationId()))
                .collection("roundProgress").document(String.valueOf(progress.getProgressId())).delete();
    }
}