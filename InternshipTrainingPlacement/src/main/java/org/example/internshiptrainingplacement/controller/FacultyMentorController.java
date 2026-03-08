package org.example.internshiptrainingplacement.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/faculty-mentor")
public class FacultyMentorController {

    @GetMapping("/approvals/pending")
    public ResponseEntity<?> getPendingApprovals() {
        return ResponseEntity.ok().build();
    }

    @PatchMapping("/approvals/{id}")
    public ResponseEntity<?> updateApproval(@PathVariable Long id) {
        return ResponseEntity.ok().build();
    }
}
