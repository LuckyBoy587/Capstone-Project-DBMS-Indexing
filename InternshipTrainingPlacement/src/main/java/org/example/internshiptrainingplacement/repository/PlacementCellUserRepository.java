package org.example.internshiptrainingplacement.repository;

import java.util.Optional;
import org.example.internshiptrainingplacement.entity.PlacementCellUser;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PlacementCellUserRepository extends JpaRepository<PlacementCellUser, Long> {

    Optional<PlacementCellUser> findByEmailIgnoreCaseAndIsActiveTrue(String email);

    boolean existsByEmailIgnoreCaseAndIsActiveTrue(String email);
}
