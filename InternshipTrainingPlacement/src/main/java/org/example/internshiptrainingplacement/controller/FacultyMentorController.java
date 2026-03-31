package org.example.internshiptrainingplacement.controller;

import jakarta.validation.Valid;
import java.util.List;
import org.example.internshiptrainingplacement.dto.ApplicationResponse;
import org.example.internshiptrainingplacement.dto.MentorApprovalUpdateRequest;
import org.example.internshiptrainingplacement.service.FacultyMentorApprovalService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/faculty-mentor")
public class FacultyMentorController {

    private final FacultyMentorApprovalService facultyMentorApprovalService;

    public FacultyMentorController(FacultyMentorApprovalService facultyMentorApprovalService) {
        this.facultyMentorApprovalService = facultyMentorApprovalService;
    }

    @GetMapping("/approvals/pending")
    public ResponseEntity<List<ApplicationResponse>> getPendingApprovals() {
        return ResponseEntity.ok(facultyMentorApprovalService.getPendingApprovals());
    }

    @GetMapping("/approvals/{id}")
    public ResponseEntity<ApplicationResponse> getApprovalDetail(@PathVariable Long id) {
        return ResponseEntity.ok(facultyMentorApprovalService.getApprovalDetail(id));
    }

    @PatchMapping("/approvals/{id}")
    public ResponseEntity<ApplicationResponse> updateApproval(@PathVariable Long id,
                                                              @Valid @RequestBody MentorApprovalUpdateRequest request) {
        return ResponseEntity.ok(facultyMentorApprovalService.updateApproval(id, request));
    }
}
