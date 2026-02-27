package org.example.internshiptrainingplacement.controller;

import jakarta.validation.Valid;
import java.math.BigDecimal;
import org.example.internshiptrainingplacement.dto.ApplicationResponse;
import org.example.internshiptrainingplacement.dto.ApplicationStatusUpdateRequest;
import org.example.internshiptrainingplacement.dto.RecruiterStudentResponse;
import org.example.internshiptrainingplacement.service.ApplicationService;
import org.example.internshiptrainingplacement.service.ReadinessService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping({"/api/recruiter", "/api/v1/recruiter"})
public class RecruiterController {

    private final ReadinessService readinessService;
    private final ApplicationService applicationService;

    public RecruiterController(ReadinessService readinessService,
                               ApplicationService applicationService) {
        this.readinessService = readinessService;
        this.applicationService = applicationService;
    }

    @GetMapping("/students")
    public Page<RecruiterStudentResponse> getStudentsForRecruiter(
            @RequestParam(required = false) String department,
            @RequestParam(required = false) BigDecimal minScore,
            @RequestParam(required = false) Integer graduationYear,
            @RequestParam(required = false) BigDecimal minCgpa,
            @PageableDefault(size = 20) Pageable pageable) {
        return readinessService.getRecruiterViewStudents(department, minScore, graduationYear, minCgpa, pageable);
    }

    @PatchMapping("/applications/{id}/status")
    public ApplicationResponse updateApplicationStatus(@PathVariable("id") Long applicationId,
                                                       @Valid @RequestBody ApplicationStatusUpdateRequest request) {
        return applicationService.updateApplicationStatus(applicationId, request);
    }
}
