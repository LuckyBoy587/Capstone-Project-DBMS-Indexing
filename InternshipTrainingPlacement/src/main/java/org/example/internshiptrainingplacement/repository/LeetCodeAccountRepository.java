package org.example.internshiptrainingplacement.repository;

import com.google.cloud.firestore.*;
import org.example.internshiptrainingplacement.config.FirestoreConfig.FirestoreIdGenerator;
import org.example.internshiptrainingplacement.entity.LeetCodeAccount;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Repository
public class LeetCodeAccountRepository {

    private final Firestore db;
    private final FirestoreIdGenerator idGenerator;

    public LeetCodeAccountRepository(Firestore db, FirestoreIdGenerator idGenerator) {
        this.db = db;
        this.idGenerator = idGenerator;
    }

    public List<LeetCodeAccount> findAll() {
        List<LeetCodeAccount> list = new ArrayList<>();
        try {
            QuerySnapshot snap = db.collection("leetcodeAccounts").get().get();
            for (QueryDocumentSnapshot doc : snap) {
                LeetCodeAccount acc = doc.toObject(LeetCodeAccount.class);
                acc.setAccountId(Long.valueOf(doc.getId()));
                list.add(acc);
            }
        } catch (Exception ignored) {}
        return list;
    }

    public Optional<LeetCodeAccount> findById(Long id) {
        if (id == null) return Optional.empty();
        try {
            DocumentSnapshot doc = db.collection("leetcodeAccounts").document(String.valueOf(id)).get().get();
            if (doc.exists()) {
                LeetCodeAccount acc = doc.toObject(LeetCodeAccount.class);
                acc.setAccountId(Long.valueOf(doc.getId()));
                return Optional.of(acc);
            }
        } catch (Exception ignored) {}
        return Optional.empty();
    }

    public Optional<LeetCodeAccount> findByStudentStudentId(Long studentId) {
        if (studentId == null) return Optional.empty();
        try {
            QuerySnapshot snap = db.collection("leetcodeAccounts")
                    .whereEqualTo("studentId", studentId)
                    .limit(1)
                    .get().get();
            if (!snap.isEmpty()) {
                DocumentSnapshot doc = snap.getDocuments().get(0);
                LeetCodeAccount acc = doc.toObject(LeetCodeAccount.class);
                acc.setAccountId(Long.valueOf(doc.getId()));
                return Optional.of(acc);
            }
        } catch (Exception ignored) {}
        return Optional.empty();
    }

    public Optional<LeetCodeAccount> findByLeetcodeUsername(String username) {
        if (username == null) return Optional.empty();
        try {
            QuerySnapshot snap = db.collection("leetcodeAccounts")
                    .whereEqualTo("leetcodeUsername", username)
                    .limit(1)
                    .get().get();
            if (!snap.isEmpty()) {
                DocumentSnapshot doc = snap.getDocuments().get(0);
                LeetCodeAccount acc = doc.toObject(LeetCodeAccount.class);
                acc.setAccountId(Long.valueOf(doc.getId()));
                return Optional.of(acc);
            }
        } catch (Exception ignored) {}
        return Optional.empty();
    }

    public LeetCodeAccount save(LeetCodeAccount account) {
        if (account == null) return null;
        if (account.getStudentId() == null && account.getStudent() != null) {
            account.setStudentId(account.getStudent().getStudentId());
        }
        if (account.getAccountId() == null) {
            // Uniqueness validation
            if (account.getStudentId() != null && findByStudentStudentId(account.getStudentId()).isPresent()) {
                throw new IllegalArgumentException("LeetCode Account already exists for this Student!");
            }
            if (account.getLeetcodeUsername() != null && findByLeetcodeUsername(account.getLeetcodeUsername()).isPresent()) {
                throw new IllegalArgumentException("LeetCode username already in use!");
            }
            account.setAccountId(idGenerator.getNextId("leetcodeAccounts"));
        }
        try {
            db.collection("leetcodeAccounts").document(String.valueOf(account.getAccountId())).set(account).get();
        } catch (Exception e) {
            throw new RuntimeException("Failed to save LeetCode account", e);
        }
        return account;
    }

    public void delete(LeetCodeAccount account) {
        if (account != null && account.getAccountId() != null) {
            deleteById(account.getAccountId());
        }
    }

    public void deleteById(Long id) {
        if (id == null) return;
        DocumentReference ref = db.collection("leetcodeAccounts").document(String.valueOf(id));
        
        // Cascade delete subcollection dailyProgress
        try {
            Iterable<DocumentReference> progresses = ref.collection("dailyProgress").listDocuments();
            for (DocumentReference prog : progresses) {
                prog.delete().get();
            }
        } catch (Exception ignored) {}
        
        try {
            ref.delete().get();
        } catch (Exception ignored) {}
    }
}
