package org.example.internshiptrainingplacement.repository;

import java.util.Optional;
import org.example.internshiptrainingplacement.entity.AssessmentScheme;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AssessmentSchemeRepository extends JpaRepository<AssessmentScheme, Long> {

    Optional<AssessmentScheme> findBySchemeNameIgnoreCaseAndSubjectTypeAndIsActiveTrue(String schemeName,
                                                                                         String subjectType);
}
