package org.example.internshiptrainingplacement.repository;

import org.example.internshiptrainingplacement.entity.ApplicationMentorApproval;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ApplicationMentorApprovalRepository extends JpaRepository<ApplicationMentorApproval, Long> {

    Optional<ApplicationMentorApproval> findByApprovalId(Long approvalId);

    default Optional<ApplicationMentorApproval> findByApplicationApplicationId(Long applicationId) {
        return findById(applicationId);
    }

    Optional<ApplicationMentorApproval> findByApplicationIdAndMentor_MentorId(Long applicationId, Long mentorId);

    default Optional<ApplicationMentorApproval> findByApplicationApplicationIdAndMentorMentorId(Long applicationId, Long mentorId) {
        return findByApplicationIdAndMentor_MentorId(applicationId, mentorId);
    }

    List<ApplicationMentorApproval> findByMentor_MentorIdAndDecisionStatusAndApplication_StatusIgnoreCase(
            Long mentorId, String decisionStatus, String applicationStatus);

    default List<ApplicationMentorApproval> findApprovalsByMentorAndDecisionAndApplicationStatus(
            Long mentorId, String decisionStatus, String applicationStatus) {
        return findByMentor_MentorIdAndDecisionStatusAndApplication_StatusIgnoreCase(mentorId, decisionStatus, applicationStatus);
    }
}
