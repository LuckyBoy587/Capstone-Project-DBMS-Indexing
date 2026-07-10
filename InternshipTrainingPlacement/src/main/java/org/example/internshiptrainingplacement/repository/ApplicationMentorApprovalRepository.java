package org.example.internshiptrainingplacement.repository;

import com.google.cloud.firestore.DocumentSnapshot;
import com.google.cloud.firestore.Firestore;
import com.google.cloud.firestore.QuerySnapshot;
import org.example.internshiptrainingplacement.entity.Application;
import org.example.internshiptrainingplacement.entity.ApplicationMentorApproval;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Repository
public class ApplicationMentorApprovalRepository {

    private final Firestore db;
    private final ApplicationRepository applicationRepository;

    public ApplicationMentorApprovalRepository(Firestore db, ApplicationRepository applicationRepository) {
        this.db = db;
        this.applicationRepository = applicationRepository;
    }

    public Optional<ApplicationMentorApproval> findById(Long approvalId) {
        if (approvalId == null) return Optional.empty();
        try {
            QuerySnapshot snap = db.collection("applications")
                    .whereEqualTo("mentorApproval.approvalId", approvalId)
                    .limit(1)
                    .get().get();
            if (!snap.isEmpty()) {
                Application app = snap.getDocuments().get(0).toObject(Application.class);
                return Optional.ofNullable(app.getMentorApproval());
            }
        } catch (Exception ignored) {}
        return Optional.empty();
    }

    public Optional<ApplicationMentorApproval> findByApplicationApplicationId(Long applicationId) {
        return applicationRepository.findById(applicationId).map(Application::getMentorApproval);
    }

    public Optional<ApplicationMentorApproval> findByApplicationApplicationIdAndMentorMentorId(Long applicationId, Long mentorId) {
        return findByApplicationApplicationId(applicationId)
                .filter(approval -> mentorId.equals(approval.getMentorId()));
    }

    public List<ApplicationMentorApproval> findApprovalsByMentorAndDecisionAndApplicationStatus(
            Long mentorId, String decisionStatus, String applicationStatus) {
        List<ApplicationMentorApproval> list = new ArrayList<>();
        if (mentorId == null) return list;
        try {
            QuerySnapshot snap = db.collection("applications")
                    .whereEqualTo("mentorApproval.mentorId", mentorId)
                    .whereEqualTo("mentorApproval.decisionStatus", decisionStatus)
                    .get().get();
            for (DocumentSnapshot doc : snap.getDocuments()) {
                Application app = doc.toObject(Application.class);
                if (app != null && app.getStatus() != null && app.getStatus().equalsIgnoreCase(applicationStatus)) {
                    if (app.getMentorApproval() != null) {
                        list.add(app.getMentorApproval());
                    }
                }
            }
        } catch (Exception ignored) {}
        return list;
    }

    public ApplicationMentorApproval save(ApplicationMentorApproval approval) {
        if (approval == null || approval.getApplicationId() == null) return approval;
        
        if (approval.getApprovalId() == null) {
            approval.setApprovalId(java.util.concurrent.ThreadLocalRandom.current().nextLong(1000, 999999));
        }

        applicationRepository.findById(approval.getApplicationId()).ifPresent(app -> {
            app.setMentorApproval(approval);
            applicationRepository.save(app);
        });
        return approval;
    }

    public void delete(ApplicationMentorApproval approval) {
        if (approval == null || approval.getApplicationId() == null) return;
        applicationRepository.findById(approval.getApplicationId()).ifPresent(app -> {
            app.setMentorApproval(null);
            applicationRepository.save(app);
        });
    }
}
