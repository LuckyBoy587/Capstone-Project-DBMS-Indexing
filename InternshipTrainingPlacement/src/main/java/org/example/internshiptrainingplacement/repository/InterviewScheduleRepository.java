package org.example.internshiptrainingplacement.repository;

import com.google.cloud.firestore.*;
import org.example.internshiptrainingplacement.config.FirestoreConfig.FirestoreIdGenerator;
import org.example.internshiptrainingplacement.entity.InterviewSchedule;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Repository
public class InterviewScheduleRepository {

    private final Firestore db;
    private final FirestoreIdGenerator idGenerator;

    public InterviewScheduleRepository(Firestore db, FirestoreIdGenerator idGenerator) {
        this.db = db;
        this.idGenerator = idGenerator;
    }

    public List<InterviewSchedule> findAll() {
        List<InterviewSchedule> list = new ArrayList<>();
        try {
            QuerySnapshot snap = db.collection("interviewSchedules").get().get();
            for (QueryDocumentSnapshot doc : snap) {
                InterviewSchedule sc = doc.toObject(InterviewSchedule.class);
                sc.setInterviewId(Long.valueOf(doc.getId()));
                list.add(sc);
            }
        } catch (Exception ignored) {}
        return list;
    }

    public Optional<InterviewSchedule> findById(Long id) {
        if (id == null) return Optional.empty();
        try {
            DocumentSnapshot doc = db.collection("interviewSchedules").document(String.valueOf(id)).get().get();
            if (doc.exists()) {
                InterviewSchedule sc = doc.toObject(InterviewSchedule.class);
                sc.setInterviewId(Long.valueOf(doc.getId()));
                return Optional.of(sc);
            }
        } catch (Exception ignored) {}
        return Optional.empty();
    }

    public InterviewSchedule save(InterviewSchedule schedule) {
        if (schedule == null) return null;
        if (schedule.getInterviewId() == null) {
            schedule.setInterviewId(idGenerator.getNextId("interviewSchedules"));
        }
        db.collection("interviewSchedules").document(String.valueOf(schedule.getInterviewId())).set(schedule);
        return schedule;
    }

    public void delete(InterviewSchedule schedule) {
        if (schedule != null && schedule.getInterviewId() != null) {
            deleteById(schedule.getInterviewId());
        }
    }

    public void deleteById(Long id) {
        if (id == null) return;
        db.collection("interviewSchedules").document(String.valueOf(id)).delete();
    }
}
