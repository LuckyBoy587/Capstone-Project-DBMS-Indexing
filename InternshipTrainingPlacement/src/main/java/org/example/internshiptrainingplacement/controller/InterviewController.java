package org.example.internshiptrainingplacement.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/interviews")
public class InterviewController {

    @PostMapping("/schedule")
    public ResponseEntity<?> scheduleInterview() {
        return ResponseEntity.ok().build();
    }

    @GetMapping("/my-schedule")
    public ResponseEntity<?> getMySchedule() {
        return ResponseEntity.ok().build();
    }
}
