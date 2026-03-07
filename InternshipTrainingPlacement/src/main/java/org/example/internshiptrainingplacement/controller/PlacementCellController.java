package org.example.internshiptrainingplacement.controller;

import jakarta.validation.Valid;
import java.security.Principal;
import java.util.List;
import org.example.internshiptrainingplacement.dto.ApplicationResponse;
import org.example.internshiptrainingplacement.dto.ApplicationStatusUpdateRequest;
import org.example.internshiptrainingplacement.dto.DriveRoundCreateRequest;
import org.example.internshiptrainingplacement.dto.DriveRoundResponse;
import org.example.internshiptrainingplacement.dto.PlacementCellDashboardResponse;
import org.example.internshiptrainingplacement.dto.PlacementDriveCreateRequest;
import org.example.internshiptrainingplacement.dto.PlacementDriveResponse;
import org.example.internshiptrainingplacement.entity.DriveStatus;
import org.example.internshiptrainingplacement.service.PlacementCellApplicationService;
import org.example.internshiptrainingplacement.service.PlacementCellDashboardService;
import org.example.internshiptrainingplacement.service.PlacementDriveService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/placement-cell")
public class PlacementCellController {

    private final PlacementDriveService driveService;
    private final PlacementCellApplicationService applicationService;
    private final PlacementCellDashboardService dashboardService;

    public PlacementCellController(PlacementDriveService driveService,
                                   PlacementCellApplicationService applicationService,
                                   PlacementCellDashboardService dashboardService) {
        this.driveService = driveService;
        this.applicationService = applicationService;
        this.dashboardService = dashboardService;
    }

    @GetMapping("/dashboard")
    public ResponseEntity<PlacementCellDashboardResponse> getDashboard() {
        return ResponseEntity.ok(dashboardService.getDashboardStats());
    }

    // Drive Management
    @PostMapping("/drives")
    public ResponseEntity<PlacementDriveResponse> createDrive(@Valid @RequestBody PlacementDriveCreateRequest request, Principal principal) {
        return ResponseEntity.status(201).body(driveService.createDrive(request, principal.getName()));
    }

    @PutMapping("/drives/{id}")
    public ResponseEntity<PlacementDriveResponse> updateDrive(@PathVariable Long id, @Valid @RequestBody PlacementDriveCreateRequest request) {
        return ResponseEntity.ok(driveService.updateDrive(id, request));
    }

    @GetMapping("/drives")
    public ResponseEntity<Page<PlacementDriveResponse>> getAllDrives(
            @RequestParam(required = false) DriveStatus status,
            @RequestParam(required = false) Long companyId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(driveService.getAllDrives(status, companyId, PageRequest.of(page, size, Sort.by("createdAt").descending())));
    }

    @GetMapping("/drives/{id}")
    public ResponseEntity<PlacementDriveResponse> getDrive(@PathVariable Long id) {
        return ResponseEntity.ok(driveService.getDrive(id));
    }

    @PatchMapping("/drives/{id}/publish")
    public ResponseEntity<PlacementDriveResponse> publishDrive(@PathVariable Long id) {
        return ResponseEntity.ok(driveService.publishDrive(id));
    }

    @PatchMapping("/drives/{id}/close")
    public ResponseEntity<PlacementDriveResponse> closeDrive(@PathVariable Long id) {
        return ResponseEntity.ok(driveService.closeDrive(id));
    }

    @PatchMapping("/drives/{id}/cancel")
    public ResponseEntity<PlacementDriveResponse> cancelDrive(@PathVariable Long id) {
        return ResponseEntity.ok(driveService.cancelDrive(id));
    }

    // Round Management
    @PostMapping("/drives/{id}/rounds")
    public ResponseEntity<DriveRoundResponse> addRound(@PathVariable Long id, @Valid @RequestBody DriveRoundCreateRequest request) {
        return ResponseEntity.status(201).body(driveService.addRound(id, request));
    }

    @GetMapping("/drives/{id}/rounds")
    public ResponseEntity<List<DriveRoundResponse>> getRounds(@PathVariable Long id) {
        return ResponseEntity.ok(driveService.getRounds(id));
    }

    // Application Management
    @GetMapping("/drives/{id}/applications")
    public ResponseEntity<Page<ApplicationResponse>> getApplicationsByDrive(
            @PathVariable Long id,
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(applicationService.getApplicationsByDrive(id, status, PageRequest.of(page, size, Sort.by("appliedAt").descending())));
    }

    @GetMapping("/applications/{id}")
    public ResponseEntity<ApplicationResponse> getApplication(@PathVariable Long id) {
        return ResponseEntity.ok(applicationService.getApplication(id));
    }

    @PatchMapping("/applications/{id}/status")
    public ResponseEntity<ApplicationResponse> updateStatus(@PathVariable Long id, @Valid @RequestBody ApplicationStatusUpdateRequest request) {
        return ResponseEntity.ok(applicationService.updateStatus(id, request));
    }
}
