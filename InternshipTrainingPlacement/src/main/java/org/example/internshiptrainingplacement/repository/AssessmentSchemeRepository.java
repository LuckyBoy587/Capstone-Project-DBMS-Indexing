package org.example.internshiptrainingplacement.repository;

import org.example.internshiptrainingplacement.entity.AssessmentScheme;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface AssessmentSchemeRepository extends JpaRepository<AssessmentScheme, Long> {

    Optional<AssessmentScheme> findBySchemeNameIgnoreCaseAndSubjectTypeAndIsActiveTrue(String schemeName, String subjectType);
}
