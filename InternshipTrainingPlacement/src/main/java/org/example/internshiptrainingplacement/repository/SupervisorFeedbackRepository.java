package org.example.internshiptrainingplacement.repository;

import com.google.cloud.firestore.Firestore;
import com.google.cloud.firestore.QuerySnapshot;
import org.example.internshiptrainingplacement.entity.Application;
import org.example.internshiptrainingplacement.entity.SupervisorFeedback;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public class SupervisorFeedbackRepository {

    private final Firestore db;
    private final ApplicationRepository applicationRepository;

    public SupervisorFeedbackRepository(Firestore db, ApplicationRepository applicationRepository) {
        this.db = db;
        this.applicationRepository = applicationRepository;
    }

    public Optional<SupervisorFeedback> findById(Long id) {
        if (id == null) return Optional.empty();
        try {
            QuerySnapshot snap = db.collection("applications")
                    .whereEqualTo("supervisorFeedback.feedbackId", id)
                    .limit(1)
                    .get().get();
            if (!snap.isEmpty()) {
                Application app = snap.getDocuments().get(0).toObject(Application.class);
                return Optional.ofNullable(app.getSupervisorFeedback());
            }
        } catch (Exception ignored) {}
        return Optional.empty();
    }

    public Optional<SupervisorFeedback> findByApplicationApplicationId(Long applicationId) {
        return applicationRepository.findById(applicationId).map(Application::getSupervisorFeedback);
    }

    public SupervisorFeedback save(SupervisorFeedback feedback) {
        if (feedback == null || feedback.getApplicationId() == null) return feedback;
        if (feedback.getFeedbackId() == null) {
            feedback.setFeedbackId(java.util.concurrent.ThreadLocalRandom.current().nextLong(1000, 999999));
        }
        applicationRepository.findById(feedback.getApplicationId()).ifPresent(app -> {
            app.setSupervisorFeedback(feedback);
            applicationRepository.save(app);
        });
        return feedback;
    }

    public void delete(SupervisorFeedback feedback) {
        if (feedback == null || feedback.getApplicationId() == null) return;
        applicationRepository.findById(feedback.getApplicationId()).ifPresent(app -> {
            app.setSupervisorFeedback(null);
            applicationRepository.save(app);
        });
    }
}
