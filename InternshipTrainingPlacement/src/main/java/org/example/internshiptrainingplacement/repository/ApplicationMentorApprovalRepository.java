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
    private final StudentRepository studentRepository;
    private final FacultyMentorRepository facultyMentorRepository;

    public ApplicationMentorApprovalRepository(Firestore db,
                                               ApplicationRepository applicationRepository,
                                               StudentRepository studentRepository,
                                               FacultyMentorRepository facultyMentorRepository) {
        this.db = db;
        this.applicationRepository = applicationRepository;
        this.studentRepository = studentRepository;
        this.facultyMentorRepository = facultyMentorRepository;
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
                return Optional.ofNullable(app.getMentorApproval())
                        .map(approval -> hydrateApproval(approval, app));
            }
        } catch (Exception ignored) {}
        return Optional.empty();
    }

    public Optional<ApplicationMentorApproval> findByApplicationApplicationId(Long applicationId) {
        return applicationRepository.findById(applicationId)
                .flatMap(app -> Optional.ofNullable(app.getMentorApproval())
                        .map(approval -> hydrateApproval(approval, app)));
    }

    /**
     * Finds the mentor approval for an application and validates that the requesting
     * mentor is actually the mentor assigned to the student who submitted the application.
     * Resolution order:
     *  1. Load the application from Firestore.
     *  2. Find the student who made the application (via StudentRepository).
     *  3. Find the FacultyMentor assigned to that student's class section
     *     (via FacultyMentorRepository).
     *  4. If the resolved mentorId matches the supplied mentorId, return the approval.
     *  5. Fall back to the mentorId stored on the approval document for backwards
     *     compatibility with records created before this fix.
     */
    public Optional<ApplicationMentorApproval> findByApplicationApplicationIdAndMentorMentorId(
            Long applicationId, Long mentorId) {

        return applicationRepository.findById(applicationId)
                .flatMap(app -> {
                    ApplicationMentorApproval approval = app.getMentorApproval();
                    if (approval == null) return Optional.empty();

                    // Derive the mentor from: application → student → classSection → mentor
                    Long resolvedMentorId = resolveMentorIdForApplication(app);

                    boolean matchesDerived   = resolvedMentorId != null && resolvedMentorId.equals(mentorId);
                    boolean matchesStored    = mentorId.equals(approval.getMentorId());

                    if (!matchesDerived && !matchesStored) {
                        return Optional.empty();
                    }

                    return Optional.of(hydrateApproval(approval, app));
                });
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
                if (app != null && app.getStatus() != null
                        && app.getStatus().equalsIgnoreCase(applicationStatus)) {
                    if (app.getMentorApproval() != null) {
                        list.add(hydrateApproval(app.getMentorApproval(), app));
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

        // If no mentorId is stored yet, derive it from the student's class section assignment.
        if (approval.getMentorId() == null) {
            applicationRepository.findById(approval.getApplicationId()).ifPresent(app -> {
                Long resolved = resolveMentorIdForApplication(app);
                if (resolved != null) {
                    approval.setMentorId(resolved);
                }
            });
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

    // ── Private helpers ───────────────────────────────────────────────────────

    /**
     * Sets the full Application object back on the approval so callers can access
     * student / company / drive fields without hitting null stubs.
     */
    private ApplicationMentorApproval hydrateApproval(ApplicationMentorApproval approval, Application app) {
        approval.setApplication(app);
        return approval;
    }

    /**
     * Resolves the mentor for an application using the correct chain:
     *   application.studentId → Student → Student.classSection → FacultyMentor
     * <p>
     * Returns null if any step in the chain cannot be resolved.
     */
    private Long resolveMentorIdForApplication(Application app) {
        if (app == null || app.getStudentId() == null) return null;

        // Step 1 – find the student who made the application
        return studentRepository.findById(app.getStudentId())
                .flatMap(student -> {
                    // Step 2 – find the FacultyMentor assigned to the student's class section
                    if (student.getClassSection() == null
                            || student.getClassSection().getId() == null) {
                        return Optional.empty();
                    }
                    return facultyMentorRepository.findByClassSection(student.getClassSection());
                })
                .map(mentor -> mentor.getMentorId())
                .orElse(null);
    }
}
