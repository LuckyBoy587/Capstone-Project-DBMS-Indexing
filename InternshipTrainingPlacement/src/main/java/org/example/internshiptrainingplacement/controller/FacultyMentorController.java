package org.example.internshiptrainingplacement.controller;

import jakarta.validation.Valid;
import java.util.List;
import org.example.internshiptrainingplacement.dto.AcademicOverviewResponse;
import org.example.internshiptrainingplacement.dto.AcademicSemesterDetailResponse;
import org.example.internshiptrainingplacement.dto.AcademicSemesterSummaryResponse;
import org.example.internshiptrainingplacement.dto.AcademicSemesterUpsertRequest;
import org.example.internshiptrainingplacement.dto.AcademicSubjectRecordResponse;
import org.example.internshiptrainingplacement.dto.AcademicSubjectUpdateRequest;
import org.example.internshiptrainingplacement.dto.ApplicationResponse;
import org.example.internshiptrainingplacement.dto.MentorAcademicMatrixRowResponse;
import org.example.internshiptrainingplacement.dto.MentorAcademicStudentListItemResponse;
import org.example.internshiptrainingplacement.dto.MentorAcademicMatrixUpdateRequest;
import org.example.internshiptrainingplacement.dto.MentorApprovalUpdateRequest;
import org.example.internshiptrainingplacement.service.AcademicPerformanceService;
import org.example.internshiptrainingplacement.service.FacultyMentorApprovalService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import org.example.internshiptrainingplacement.dto.MentorProfileResponse;
import org.example.internshiptrainingplacement.dto.MentorProfileUpdateRequest;
import org.example.internshiptrainingplacement.service.FacultyMentorService;

@RestController
@RequestMapping("/api/v1/faculty-mentor")
public class FacultyMentorController {

    private final FacultyMentorApprovalService facultyMentorApprovalService;
    private final AcademicPerformanceService academicPerformanceService;
    private final FacultyMentorService facultyMentorService;

    public FacultyMentorController(FacultyMentorApprovalService facultyMentorApprovalService,
                                   AcademicPerformanceService academicPerformanceService,
                                   FacultyMentorService facultyMentorService) {
        this.facultyMentorApprovalService = facultyMentorApprovalService;
        this.academicPerformanceService = academicPerformanceService;
        this.facultyMentorService = facultyMentorService;
    }

    @GetMapping("/profile")
    public ResponseEntity<MentorProfileResponse> getProfile() {
        return ResponseEntity.ok(facultyMentorService.getMentorProfile());
    }

    @PutMapping("/profile")
    public ResponseEntity<MentorProfileResponse> updateProfile(@Valid @RequestBody MentorProfileUpdateRequest request) {
        return ResponseEntity.ok(facultyMentorService.updateMentorProfile(request));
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

    @GetMapping("/students/{studentId}/academics")
    public ResponseEntity<AcademicOverviewResponse> getStudentAcademics(@PathVariable Long studentId) {
        return ResponseEntity.ok(academicPerformanceService.getMentorStudentAcademics(studentId));
    }

    @GetMapping("/academics/students")
    public ResponseEntity<Page<MentorAcademicStudentListItemResponse>> getAcademicStudents(
            @RequestParam(required = false) Integer academicYear,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        PageRequest pageable = PageRequest.of(page, size, Sort.by("fullName").ascending());
        return ResponseEntity.ok(academicPerformanceService.getMentorAcademicStudents(academicYear, pageable));
    }

    @GetMapping("/academics/students/{studentId}/matrix")
    public ResponseEntity<MentorAcademicMatrixRowResponse> getStudentAcademicMatrix(
            @PathVariable Long studentId,
            @RequestParam(required = false) Integer academicYear,
            @RequestParam Integer semesterNo) {
        return ResponseEntity.ok(academicPerformanceService.getMentorStudentAcademicMatrix(studentId, academicYear, semesterNo));
    }

    @GetMapping("/academics/matrix")
    public ResponseEntity<Page<MentorAcademicMatrixRowResponse>> getAcademicMatrix(
            @RequestParam(required = false) Integer academicYear,
            @RequestParam Integer semesterNo,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        PageRequest pageable = PageRequest.of(page, size, Sort.by("fullName").ascending());
        return ResponseEntity.ok(academicPerformanceService.getMentorAcademicMatrix(
                academicYear,
                semesterNo,
                pageable));
    }

    @PutMapping("/academics/matrix/students/{studentId}")
    public ResponseEntity<MentorAcademicMatrixRowResponse> updateAcademicMatrixRow(
            @PathVariable Long studentId,
            @Valid @RequestBody MentorAcademicMatrixUpdateRequest request) {
        return ResponseEntity.ok(academicPerformanceService.upsertMentorMatrixRow(studentId, request));
    }

    @PostMapping("/students/{studentId}/academics/{semester}")
    public ResponseEntity<AcademicSemesterDetailResponse> upsertStudentSemesterAcademics(
            @PathVariable Long studentId,
            @PathVariable("semester") Integer semesterNo,
            @Valid @RequestBody AcademicSemesterUpsertRequest request) {
        return ResponseEntity.ok(academicPerformanceService.upsertMentorSemester(studentId, semesterNo, request));
    }

    @PutMapping("/academic-subject-records/{id}")
    public ResponseEntity<AcademicSubjectRecordResponse> updateAcademicSubjectRecord(
            @PathVariable("id") Long subjectRecordId,
            @Valid @RequestBody AcademicSubjectUpdateRequest request) {
        return ResponseEntity.ok(academicPerformanceService.updateSubjectRecord(subjectRecordId, request));
    }

    @PatchMapping("/academics/{semesterRecordId}/publish")
    public ResponseEntity<AcademicSemesterSummaryResponse> publishAcademicSemester(
            @PathVariable Long semesterRecordId) {
        return ResponseEntity.ok(academicPerformanceService.publishSemester(semesterRecordId));
    }

    @PatchMapping("/academics/publish-all")
    public ResponseEntity<Void> publishAllSemesterAcademics(
            @RequestParam(required = false) Integer academicYear,
            @RequestParam Integer semesterNo) {
        academicPerformanceService.publishAllSemestersForMentor(academicYear, semesterNo);
        return ResponseEntity.ok().build();
    }

    @PatchMapping("/academics/{semesterRecordId}/lock")
    public ResponseEntity<AcademicSemesterSummaryResponse> lockAcademicSemester(
            @PathVariable Long semesterRecordId) {
        return ResponseEntity.ok(academicPerformanceService.lockSemester(semesterRecordId));
    }
}
