package org.example.internshiptrainingplacement.controller;

import java.util.List;
import org.example.internshiptrainingplacement.dto.RecruiterStudentResponse;
import org.example.internshiptrainingplacement.service.ReadinessService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/recruiter")
public class RecruiterController {

    private final ReadinessService readinessService;

    public RecruiterController(ReadinessService readinessService) {
        this.readinessService = readinessService;
    }

    @GetMapping("/students")
    public List<RecruiterStudentResponse> getStudentsForRecruiter() {
        return readinessService.getRecruiterViewStudents();
    }

    @GetMapping("/test")
    public String testEndpoint() {
        return "Recruiter endpoint is working!";
    }
}