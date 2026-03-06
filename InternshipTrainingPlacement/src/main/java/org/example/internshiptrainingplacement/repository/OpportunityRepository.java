package org.example.internshiptrainingplacement.repository;

import java.util.List;
import org.example.internshiptrainingplacement.entity.Opportunity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface OpportunityRepository extends JpaRepository<Opportunity, Long> {
    List<Opportunity> findByStatus(String status);
}
