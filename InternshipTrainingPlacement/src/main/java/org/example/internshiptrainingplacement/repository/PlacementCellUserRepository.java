package org.example.internshiptrainingplacement.repository;

import org.example.internshiptrainingplacement.entity.PlacementCellUser;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface PlacementCellUserRepository extends JpaRepository<PlacementCellUser, Long> {

    Optional<PlacementCellUser> findByEmailIgnoreCaseAndIsActiveTrue(String email);

    boolean existsByEmailIgnoreCaseAndIsActiveTrue(String email);
}
