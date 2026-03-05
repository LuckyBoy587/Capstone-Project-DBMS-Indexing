package org.example.internshiptrainingplacement.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/placement-cell")
public class PlacementCellController {

    @PostMapping("/opportunities")
    public ResponseEntity<?> createOpportunity() {
        return ResponseEntity.ok().build();
    }

    @GetMapping("/opportunities")
    public ResponseEntity<?> listOpportunities() {
        return ResponseEntity.ok().build();
    }

    @GetMapping("/applications")
    public ResponseEntity<?> listAllApplications() {
        return ResponseEntity.ok().build();
    }

    @GetMapping("/analytics/stats")
    public ResponseEntity<?> getStats() {
        return ResponseEntity.ok().build();
    }

    @PatchMapping("/applications/{id}/verify")
    public ResponseEntity<?> verifyApplication(@PathVariable Long id) {
        return ResponseEntity.ok().build();
    }
}
