package org.example.internshiptrainingplacement.repository;

import com.google.cloud.firestore.*;
import org.example.internshiptrainingplacement.config.FirestoreConfig.FirestoreIdGenerator;
import org.example.internshiptrainingplacement.entity.DailyCodingProgress;
import org.example.internshiptrainingplacement.entity.LeetCodeAccount;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

@Repository
public class DailyCodingProgressRepository {

    private final Firestore db;
    private final FirestoreIdGenerator idGenerator;
    private final LeetCodeAccountRepository accountRepository;

    public DailyCodingProgressRepository(Firestore db, FirestoreIdGenerator idGenerator, LeetCodeAccountRepository accountRepository) {
        this.db = db;
        this.idGenerator = idGenerator;
        this.accountRepository = accountRepository;
    }

    private String formatDate(LocalDate date) {
        return date == null ? null : date.format(DateTimeFormatter.ISO_LOCAL_DATE);
    }

    public Optional<DailyCodingProgress> findByAccountAccountIdAndProgressDate(Long accountId, LocalDate progressDate) {
        if (accountId == null || progressDate == null) return Optional.empty();
        try {
            QuerySnapshot snap = db.collection("leetcodeAccounts").document(String.valueOf(accountId))
                    .collection("dailyProgress")
                    .whereEqualTo("progressDate", formatDate(progressDate))
                    .limit(1)
                    .get().get();
            if (!snap.isEmpty()) {
                DocumentSnapshot doc = snap.getDocuments().get(0);
                DailyCodingProgress prog = doc.toObject(DailyCodingProgress.class);
                prog.setProgressId(Long.valueOf(doc.getId()));
                return Optional.of(prog);
            }
        } catch (Exception ignored) {}
        return Optional.empty();
    }

    public Optional<DailyCodingProgress> findByStudentStudentIdAndProgressDate(Long studentId, LocalDate progressDate) {
        Optional<LeetCodeAccount> acc = accountRepository.findByStudentStudentId(studentId);
        if (acc.isEmpty()) return Optional.empty();
        return findByAccountAccountIdAndProgressDate(acc.get().getAccountId(), progressDate);
    }

    public Optional<DailyCodingProgress> findTopByStudentStudentIdOrderByProgressDateDesc(Long studentId) {
        Optional<LeetCodeAccount> acc = accountRepository.findByStudentStudentId(studentId);
        if (acc.isEmpty()) return Optional.empty();
        try {
            QuerySnapshot snap = db.collection("leetcodeAccounts").document(String.valueOf(acc.get().getAccountId()))
                    .collection("dailyProgress")
                    .orderBy("progressDate", Query.Direction.DESCENDING)
                    .limit(1)
                    .get().get();
            if (!snap.isEmpty()) {
                DocumentSnapshot doc = snap.getDocuments().get(0);
                DailyCodingProgress prog = doc.toObject(DailyCodingProgress.class);
                prog.setProgressId(Long.valueOf(doc.getId()));
                return Optional.of(prog);
            }
        } catch (Exception ignored) {}
        return Optional.empty();
    }

    public long countByStudentStudentIdAndProgressDateBetweenAndProblemsSolvedTodayGreaterThan(
            Long studentId, LocalDate fromDate, LocalDate toDate, Integer minSolvedToday) {
        Optional<LeetCodeAccount> acc = accountRepository.findByStudentStudentId(studentId);
        if (acc.isEmpty()) return 0;
        try {
            QuerySnapshot snap = db.collection("leetcodeAccounts").document(String.valueOf(acc.get().getAccountId()))
                    .collection("dailyProgress")
                    .whereGreaterThanOrEqualTo("progressDate", formatDate(fromDate))
                    .whereLessThanOrEqualTo("progressDate", formatDate(toDate))
                    .get().get();
            long count = 0;
            for (QueryDocumentSnapshot doc : snap) {
                Long solved = doc.getLong("problemsSolvedToday");
                if (solved != null && solved > minSolvedToday) {
                    count++;
                }
            }
            return count;
        } catch (Exception ignored) {}
        return 0;
    }

    public List<DailyCodingProgress> findByStudentStudentIdAndProgressDateBetweenOrderByProgressDateAsc(
            Long studentId, LocalDate fromDate, LocalDate toDate) {
        List<DailyCodingProgress> list = new ArrayList<>();
        Optional<LeetCodeAccount> acc = accountRepository.findByStudentStudentId(studentId);
        if (acc.isEmpty()) return list;
        try {
            QuerySnapshot snap = db.collection("leetcodeAccounts").document(String.valueOf(acc.get().getAccountId()))
                    .collection("dailyProgress")
                    .whereGreaterThanOrEqualTo("progressDate", formatDate(fromDate))
                    .whereLessThanOrEqualTo("progressDate", formatDate(toDate))
                    .orderBy("progressDate", Query.Direction.ASCENDING)
                    .get().get();
            for (QueryDocumentSnapshot doc : snap) {
                DailyCodingProgress prog = doc.toObject(DailyCodingProgress.class);
                prog.setProgressId(Long.valueOf(doc.getId()));
                list.add(prog);
            }
        } catch (Exception ignored) {}
        return list;
    }

    public Page<DailyCodingProgress> findByStudentStudentIdOrderByProgressDateDesc(Long studentId, Pageable pageable) {
        List<DailyCodingProgress> list = new ArrayList<>();
        Optional<LeetCodeAccount> acc = accountRepository.findByStudentStudentId(studentId);
        if (acc.isPresent()) {
            try {
                QuerySnapshot snap = db.collection("leetcodeAccounts").document(String.valueOf(acc.get().getAccountId()))
                        .collection("dailyProgress")
                        .orderBy("progressDate", Query.Direction.DESCENDING)
                        .get().get();
                for (QueryDocumentSnapshot doc : snap) {
                    DailyCodingProgress prog = doc.toObject(DailyCodingProgress.class);
                    prog.setProgressId(Long.valueOf(doc.getId()));
                    list.add(prog);
                }
            } catch (Exception ignored) {}
        }
        
        // In-memory pagination
        int start = (int) pageable.getOffset();
        int end = Math.min((start + pageable.getPageSize()), list.size());
        List<DailyCodingProgress> subList = (start <= list.size()) ? list.subList(start, end) : Collections.emptyList();
        return new PageImpl<>(subList, pageable, list.size());
    }

    public DailyCodingProgress save(DailyCodingProgress progress) {
        if (progress == null || progress.getAccountId() == null) return progress;
        if (progress.getProgressId() == null) {
            // Uniqueness validation (accountId + progressDate)
            if (progress.getProgressDate() != null) {
                findByAccountAccountIdAndProgressDate(progress.getAccountId(), progress.getProgressDate()).ifPresent(existing -> {
                    progress.setProgressId(existing.getProgressId());
                });
            }
            if (progress.getProgressId() == null) {
                progress.setProgressId(idGenerator.getNextId("dailyProgress"));
            }
        }
        
        // If progressDate is LocalDate, make sure it is serialized correctly in Firestore.
        // We will store formatted string for query indexing and ease of use.
        try {
            db.collection("leetcodeAccounts").document(String.valueOf(progress.getAccountId()))
                    .collection("dailyProgress").document(String.valueOf(progress.getProgressId())).set(progress).get();
        } catch (Exception e) {
            throw new RuntimeException("Failed to save daily progress", e);
        }
        return progress;
    }

    public void delete(DailyCodingProgress progress) {
        if (progress == null || progress.getAccountId() == null || progress.getProgressId() == null) return;
        try {
            db.collection("leetcodeAccounts").document(String.valueOf(progress.getAccountId()))
                    .collection("dailyProgress").document(String.valueOf(progress.getProgressId())).delete().get();
        } catch (Exception ignored) {}
    }
}
