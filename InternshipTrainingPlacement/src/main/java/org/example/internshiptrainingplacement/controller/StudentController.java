package org.example.internshiptrainingplacement.controller;

import org.example.internshiptrainingplacement.dto.ProgressSyncResponse;
import org.example.internshiptrainingplacement.dto.ReadinessScoreResponse;
import org.example.internshiptrainingplacement.dto.StudentProfileResponse;
import org.example.internshiptrainingplacement.service.ProgressService;
import org.example.internshiptrainingplacement.service.ReadinessService;
import org.example.internshiptrainingplacement.service.StudentService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/students/me")
public class StudentController {

    private final StudentService studentService;
    private final ProgressService progressService;
    private final ReadinessService readinessService;

    public StudentController(StudentService studentService,
                             ProgressService progressService,
                             ReadinessService readinessService) {
        this.studentService = studentService;
        this.progressService = progressService;
        this.readinessService = readinessService;
    }

    @GetMapping
    public StudentProfileResponse getMyProfile() {
        return studentService.getMyProfile();
    }

    @PostMapping("/progress/sync")
    public ProgressSyncResponse syncMyProgress() {
        return progressService.syncTodayProgress();
    }

    @PostMapping("/readiness/compute")
    public ReadinessScoreResponse computeReadiness() {
        return readinessService.computeMyReadiness();
    }

    @GetMapping("/readiness/latest")
    public ReadinessScoreResponse getLatestReadiness() {
        return readinessService.getMyLatestReadiness();
    }
}