package org.example.internshiptrainingplacement.repository;

import com.google.cloud.firestore.*;
import org.example.internshiptrainingplacement.config.FirestoreConfig.FirestoreIdGenerator;
import org.example.internshiptrainingplacement.entity.PlacementCellUser;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Repository
public class PlacementCellUserRepository {

    private final Firestore db;
    private final FirestoreIdGenerator idGenerator;

    public PlacementCellUserRepository(Firestore db, FirestoreIdGenerator idGenerator) {
        this.db = db;
        this.idGenerator = idGenerator;
    }

    public List<PlacementCellUser> findAll() {
        List<PlacementCellUser> list = new ArrayList<>();
        try {
            QuerySnapshot snap = db.collection("placementUsers").get().get();
            for (QueryDocumentSnapshot doc : snap) {
                PlacementCellUser u = doc.toObject(PlacementCellUser.class);
                u.setPlacementUserId(Long.valueOf(doc.getId()));
                list.add(u);
            }
        } catch (Exception ignored) {}
        return list;
    }

    public Optional<PlacementCellUser> findById(Long id) {
        if (id == null) return Optional.empty();
        try {
            DocumentSnapshot doc = db.collection("placementUsers").document(String.valueOf(id)).get().get();
            if (doc.exists()) {
                PlacementCellUser u = doc.toObject(PlacementCellUser.class);
                u.setPlacementUserId(Long.valueOf(doc.getId()));
                return Optional.of(u);
            }
        } catch (Exception ignored) {}
        return Optional.empty();
    }

    public Optional<PlacementCellUser> findByEmailIgnoreCaseAndIsActiveTrue(String email) {
        if (email == null) return Optional.empty();
        try {
            QuerySnapshot snap = db.collection("placementUsers").get().get();
            for (QueryDocumentSnapshot doc : snap) {
                String uEmail = doc.getString("email");
                if (uEmail != null && uEmail.equalsIgnoreCase(email)) {
                    Boolean active = doc.getBoolean("isActive");
                    if (active != null && active) {
                        PlacementCellUser u = doc.toObject(PlacementCellUser.class);
                        u.setPlacementUserId(Long.valueOf(doc.getId()));
                        return Optional.of(u);
                    }
                }
            }
        } catch (Exception ignored) {}
        return Optional.empty();
    }

    public boolean existsByEmailIgnoreCaseAndIsActiveTrue(String email) {
        return findByEmailIgnoreCaseAndIsActiveTrue(email).isPresent();
    }

    public PlacementCellUser save(PlacementCellUser user) {
        if (user == null) return null;
        if (user.getPlacementUserId() == null) {
            // Uniqueness validation (email)
            if (user.getEmail() != null) {
                try {
                    QuerySnapshot snap = db.collection("placementUsers")
                            .whereEqualTo("email", user.getEmail())
                            .get().get();
                    if (!snap.isEmpty()) {
                        throw new IllegalArgumentException("Placement User email already registered!");
                    }
                } catch (Exception ignored) {}
            }
            user.setPlacementUserId(idGenerator.getNextId("placementUsers"));
        }
        db.collection("placementUsers").document(String.valueOf(user.getPlacementUserId())).set(user);
        return user;
    }

    public void delete(PlacementCellUser user) {
        if (user != null && user.getPlacementUserId() != null) {
            deleteById(user.getPlacementUserId());
        }
    }

    public void deleteById(Long id) {
        if (id == null) return;
        db.collection("placementUsers").document(String.valueOf(id)).delete();
    }
}
