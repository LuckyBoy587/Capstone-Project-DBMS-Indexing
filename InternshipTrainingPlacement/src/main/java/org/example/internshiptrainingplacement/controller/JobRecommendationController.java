package org.example.internshiptrainingplacement.controller;

import org.example.internshiptrainingplacement.dto.BatchVectorizationResponse;
import org.example.internshiptrainingplacement.dto.JobRecommendationResponse;
import org.example.internshiptrainingplacement.service.JobRecommendationService;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping({"/api/recommendations", "/api/v1/recommendations"})
public class JobRecommendationController {

    private final JobRecommendationService recommendationService;

    public JobRecommendationController(JobRecommendationService recommendationService) {
        this.recommendationService = recommendationService;
    }

    @GetMapping("/jobs")
    public List<JobRecommendationResponse> getMyRecommendations(@RequestParam(defaultValue = "10") int limit) {
        return recommendationService.getRecommendationsForCurrentStudent(limit);
    }

    @PostMapping("/backfill-student-vectors")
    public BatchVectorizationResponse backfillStudentVectors() {
        return recommendationService.backfillMissingStudentVectors();
    }

    @PostMapping("/recreate-job-vectors")
    public BatchVectorizationResponse recreateJobVectors() {
        return recommendationService.recreateAllJobVectors();
    }
}
