package org.example.internshiptrainingplacement.repository;

import com.google.cloud.firestore.*;
import org.example.internshiptrainingplacement.config.FirestoreConfig.FirestoreIdGenerator;
import org.example.internshiptrainingplacement.entity.ReadinessScore;
import org.example.internshiptrainingplacement.entity.Student;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.*;

@Repository
public class ReadinessScoreRepository {

    private final Firestore db;
    private final FirestoreIdGenerator idGenerator;
    private final StudentRepository studentRepository;

    public ReadinessScoreRepository(Firestore db, FirestoreIdGenerator idGenerator, StudentRepository studentRepository) {
        this.db = db;
        this.idGenerator = idGenerator;
        this.studentRepository = studentRepository;
    }

    public Optional<ReadinessScore> findTopByStudentStudentIdOrderByComputedAtDescScoreIdDesc(Long studentId) {
        if (studentId == null) return Optional.empty();
        try {
            QuerySnapshot snap = db.collection("students").document(String.valueOf(studentId))
                    .collection("readinessScores")
                    .orderBy("computedAt", Query.Direction.DESCENDING)
                    .limit(1)
                    .get().get();
            if (!snap.isEmpty()) {
                DocumentSnapshot doc = snap.getDocuments().get(0);
                ReadinessScore sc = doc.toObject(ReadinessScore.class);
                sc.setScoreId(Long.valueOf(doc.getId()));
                return Optional.of(sc);
            }
        } catch (Exception ignored) {}
        return Optional.empty();
    }

    public Optional<ReadinessScore> findTopByStudentStudentIdAndComputedAtBetweenOrderByComputedAtDescScoreIdDesc(
            Long studentId, LocalDateTime dayStart, LocalDateTime dayEnd) {
        if (studentId == null) return Optional.empty();
        try {
            QuerySnapshot snap = db.collection("students").document(String.valueOf(studentId))
                    .collection("readinessScores")
                    .whereGreaterThanOrEqualTo("computedAt", Date.from(dayStart.atZone(ZoneId.systemDefault()).toInstant()))
                    .whereLessThanOrEqualTo("computedAt", Date.from(dayEnd.atZone(ZoneId.systemDefault()).toInstant()))
                    .orderBy("computedAt", Query.Direction.DESCENDING)
                    .limit(1)
                    .get().get();
            if (!snap.isEmpty()) {
                DocumentSnapshot doc = snap.getDocuments().get(0);
                ReadinessScore sc = doc.toObject(ReadinessScore.class);
                sc.setScoreId(Long.valueOf(doc.getId()));
                return Optional.of(sc);
            }
        } catch (Exception ignored) {}
        return Optional.empty();
    }

    public List<ReadinessScore> findByStudentStudentIdAndComputedAtBetweenOrderByComputedAtAscScoreIdAsc(
            Long studentId, LocalDateTime from, LocalDateTime to) {
        List<ReadinessScore> list = new ArrayList<>();
        if (studentId == null) return list;
        try {
            QuerySnapshot snap = db.collection("students").document(String.valueOf(studentId))
                    .collection("readinessScores")
                    .whereGreaterThanOrEqualTo("computedAt", Date.from(from.atZone(ZoneId.systemDefault()).toInstant()))
                    .whereLessThanOrEqualTo("computedAt", Date.from(to.atZone(ZoneId.systemDefault()).toInstant()))
                    .orderBy("computedAt", Query.Direction.ASCENDING)
                    .get().get();
            for (QueryDocumentSnapshot doc : snap) {
                ReadinessScore sc = doc.toObject(ReadinessScore.class);
                sc.setScoreId(Long.valueOf(doc.getId()));
                list.add(sc);
            }
        } catch (Exception ignored) {}
        return list;
    }

    public ReadinessScore save(ReadinessScore score) {
        if (score == null || score.getStudentId() == null) return score;
        if (score.getScoreId() == null) {
            score.setScoreId(idGenerator.getNextId("readinessScores"));
        }
        
        // Save to subcollection
        try {
            db.collection("students").document(String.valueOf(score.getStudentId()))
                    .collection("readinessScores").document(String.valueOf(score.getScoreId())).set(score).get();
        } catch (Exception ignored) {}
        
        // Denormalize the latest score onto the Student document
        studentRepository.findById(score.getStudentId()).ifPresent(student -> {
            student.setTotalScore(score.getTotalScore());
            studentRepository.save(student);
        });
        
        return score;
    }

    public Page<ReadinessScore> findLatestScoresForRecruiter(String department,
                                                            BigDecimal minScore,
                                                            Integer graduationYear,
                                                            BigDecimal minCgpa,
                                                            Pageable pageable) {
        List<ReadinessScore> results = new ArrayList<>();
        try {
            // Retrieve active students who match the criteria
            Query query = db.collection("students").whereEqualTo("isActive", true);
            if (department != null && !department.trim().isEmpty()) {
                query = query.whereEqualTo("department", department.trim());
            }
            if (graduationYear != null) {
                query = query.whereEqualTo("graduationYear", graduationYear);
            }
            
            QuerySnapshot snap = query.get().get();
            for (QueryDocumentSnapshot doc : snap) {
                Student student = doc.toObject(Student.class);
                student.setStudentId(Long.valueOf(doc.getId()));

                // Filter by CGPA in memory or in query
                if (minCgpa != null && (student.getCgpa() == null || student.getCgpa().compareTo(minCgpa) < 0)) {
                    continue;
                }
                
                // Filter by total readiness score
                if (minScore != null && (student.getTotalScore() == null || student.getTotalScore().compareTo(minScore) < 0)) {
                    continue;
                }

                // Fetch latest score from subcollection to populate detailed breakdown
                Optional<ReadinessScore> latestOpt = findTopByStudentStudentIdOrderByComputedAtDescScoreIdDesc(student.getStudentId());
                if (latestOpt.isPresent()) {
                    results.add(latestOpt.get());
                } else if (student.getTotalScore() != null) {
                    // Fallback to dynamic creation from student denormalized data
                    ReadinessScore dummy = new ReadinessScore();
                    dummy.setStudentId(student.getStudentId());
                    dummy.setTotalScore(student.getTotalScore());
                    dummy.setDsaScore(student.getTotalScore()); // mock breakdowns if missing doc
                    dummy.setConsistencyScore(BigDecimal.ZERO);
                    dummy.setAcademicScore(student.getCgpa() != null ? student.getCgpa().multiply(BigDecimal.TEN) : BigDecimal.ZERO);
                    dummy.setSkillScore(BigDecimal.ZERO);
                    dummy.setComputedAt(LocalDateTime.now());
                    results.add(dummy);
                }
            }
        } catch (Exception ignored) {}

        // In-memory pagination
        int start = (int) pageable.getOffset();
        int end = Math.min((start + pageable.getPageSize()), results.size());
        List<ReadinessScore> subList = (start <= results.size()) ? results.subList(start, end) : Collections.emptyList();
        return new PageImpl<>(subList, pageable, results.size());
    }
}
