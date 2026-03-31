package org.example.internshiptrainingplacement.repository;

import java.util.List;
import java.util.Optional;
import org.example.internshiptrainingplacement.entity.ApplicationMentorApproval;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ApplicationMentorApprovalRepository extends JpaRepository<ApplicationMentorApproval, Long> {

    Optional<ApplicationMentorApproval> findByApplicationApplicationId(Long applicationId);

    Optional<ApplicationMentorApproval> findByApplicationApplicationIdAndMentorMentorId(Long applicationId, Long mentorId);

    @Query("SELECT ama FROM ApplicationMentorApproval ama " +
           "WHERE ama.mentor.mentorId = :mentorId " +
           "AND ama.decisionStatus = :decisionStatus " +
           "AND LOWER(ama.application.status) = :applicationStatus " +
           "ORDER BY ama.createdAt ASC")
    List<ApplicationMentorApproval> findApprovalsByMentorAndDecisionAndApplicationStatus(
            @Param("mentorId") Long mentorId,
            @Param("decisionStatus") String decisionStatus,
            @Param("applicationStatus") String applicationStatus);
}
