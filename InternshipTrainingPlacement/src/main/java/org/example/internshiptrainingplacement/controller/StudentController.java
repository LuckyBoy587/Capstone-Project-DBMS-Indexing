package org.example.internshiptrainingplacement.controller;

import jakarta.validation.Valid;
import java.time.LocalDate;
import java.util.List;
import org.example.internshiptrainingplacement.dto.ApplicationCreateRequest;
import org.example.internshiptrainingplacement.dto.ApplicationResponse;
import org.example.internshiptrainingplacement.dto.AcademicCgpaResponse;
import org.example.internshiptrainingplacement.dto.AcademicOverviewResponse;
import org.example.internshiptrainingplacement.dto.AcademicSemesterDetailResponse;
import org.example.internshiptrainingplacement.dto.LeetCodeAccountRequest;
import org.example.internshiptrainingplacement.dto.LeetCodeStatusResponse;
import org.example.internshiptrainingplacement.dto.PlacementDriveResponse;
import org.example.internshiptrainingplacement.dto.ProgressSyncResponse;
import org.example.internshiptrainingplacement.dto.ResumeDownloadResponse;
import org.example.internshiptrainingplacement.dto.ResumeUploadResponse;
import org.example.internshiptrainingplacement.dto.ReadinessBreakdownResponse;
import org.example.internshiptrainingplacement.dto.ReadinessHistoryItemResponse;
import org.example.internshiptrainingplacement.dto.ReadinessScoreResponse;
import org.example.internshiptrainingplacement.dto.StudentProfileResponse;
import org.example.internshiptrainingplacement.dto.StudentProgressResponse;
import org.example.internshiptrainingplacement.dto.ResumeSkillSuggestion;
import org.example.internshiptrainingplacement.dto.StudentSkillCreateRequest;
import org.example.internshiptrainingplacement.dto.ApplicationTimelineResponse;
import org.example.internshiptrainingplacement.dto.RoundProgressResponse;
import org.example.internshiptrainingplacement.dto.StudentSkillResponse;
import org.example.internshiptrainingplacement.dto.StudentSkillUpdateRequest;
import org.example.internshiptrainingplacement.service.AuthenticatedStudentService;
import org.example.internshiptrainingplacement.service.ApplicationService;
import org.example.internshiptrainingplacement.service.ApplicationRoundProgressService;
import org.example.internshiptrainingplacement.service.AcademicPerformanceService;
import org.example.internshiptrainingplacement.service.AcademicCgpaService;
import org.example.internshiptrainingplacement.service.ProgressService;
import org.example.internshiptrainingplacement.service.ReadinessService;
import org.example.internshiptrainingplacement.service.ResumeService;
import org.example.internshiptrainingplacement.service.StudentService;
import org.example.internshiptrainingplacement.service.StudentSkillService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import org.example.internshiptrainingplacement.dto.StudentSectionUpdateRequest;

@RestController
@RequestMapping({"/api/student", "/api/v1/students/me"})
public class StudentController {

    private final StudentService studentService;
    private final ProgressService progressService;
    private final ReadinessService readinessService;
    private final ApplicationService applicationService;
    private final ApplicationRoundProgressService roundProgressService;
    private final StudentSkillService studentSkillService;
    private final ResumeService resumeService;
    private final AuthenticatedStudentService authenticatedStudentService;
    private final AcademicPerformanceService academicPerformanceService;
    private final AcademicCgpaService academicCgpaService;

    public StudentController(StudentService studentService,
                             ProgressService progressService,
                             ReadinessService readinessService,
                             ApplicationService applicationService,
                             ApplicationRoundProgressService roundProgressService,
                             StudentSkillService studentSkillService,
                             ResumeService resumeService,
                             AuthenticatedStudentService authenticatedStudentService,
                             AcademicPerformanceService academicPerformanceService,
                             AcademicCgpaService academicCgpaService) {
        this.studentService = studentService;
        this.progressService = progressService;
        this.readinessService = readinessService;
        this.applicationService = applicationService;
        this.roundProgressService = roundProgressService;
        this.studentSkillService = studentSkillService;
        this.resumeService = resumeService;
        this.authenticatedStudentService = authenticatedStudentService;
        this.academicPerformanceService = academicPerformanceService;
        this.academicCgpaService = academicCgpaService;
    }

    @GetMapping({"", "/profile"})
    public StudentProfileResponse getMyProfile() {
        return studentService.getMyProfile();
    }

    @PutMapping("/profile/section")
    public StudentProfileResponse updateSection(@Valid @RequestBody StudentSectionUpdateRequest request) {
        return studentService.updateMySection(request.section());
    }

    @GetMapping("/progress")
    public Page<StudentProgressResponse> getMyProgress(@PageableDefault(size = 30) Pageable pageable) {
        return progressService.getMyProgress(pageable);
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

    @GetMapping("/readiness/breakdown")
    public ReadinessBreakdownResponse getReadinessBreakdown() {
        return readinessService.getMyReadinessBreakdown();
    }

    @GetMapping("/readiness/history")
    public List<ReadinessHistoryItemResponse> getReadinessHistory(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        return readinessService.getMyReadinessHistory(from, to);
    }

    @GetMapping("/academics")
    public AcademicOverviewResponse getMyAcademics() {
        return academicPerformanceService.getMyAcademicOverview();
    }

    @GetMapping("/academics/cgpa")
    public AcademicCgpaResponse getMyAcademicCgpa() {
        Long studentId = authenticatedStudentService.getAuthenticatedStudent().getStudentId();
        return academicCgpaService.calculateForStudent(studentId);
    }

    @GetMapping("/academics/{semester}")
    public AcademicSemesterDetailResponse getMySemesterAcademics(
            @PathVariable("semester") Integer semesterNo,
            @RequestParam(required = false) Integer academicYear) {
        return academicPerformanceService.getMySemesterDetail(semesterNo, academicYear);
    }

    @GetMapping("/leetcode/status")
    public LeetCodeStatusResponse getLeetCodeStatus() {
        return progressService.getMyLeetCodeStatus();
    }

    @PostMapping("/leetcode")
    public LeetCodeStatusResponse linkLeetCode(@Valid @RequestBody LeetCodeAccountRequest request) {
        return progressService.linkLeetCodeAccount(request);
    }

    @GetMapping("/applications")
    public Page<ApplicationResponse> getMyApplications(@PageableDefault(size = 10) Pageable pageable) {
        return applicationService.getMyApplications(pageable);
    }

    @PostMapping("/applications")
    public ApplicationResponse apply(@Valid @RequestBody ApplicationCreateRequest request) {
        return applicationService.apply(request);
    }

    @GetMapping("/applications/{id}")
    public ApplicationResponse getMyApplication(@PathVariable("id") Long applicationId) {
        return applicationService.getMyApplication(applicationId);
    }

    @GetMapping("/applications/{id}/round-progress")
    public List<RoundProgressResponse> getMyApplicationRoundProgress(@PathVariable("id") Long applicationId) {
        return roundProgressService.getMyApplicationRoundProgress(applicationId);
    }

    @GetMapping("/applications/{id}/timeline")
    public ApplicationTimelineResponse getMyApplicationTimeline(@PathVariable("id") Long applicationId) {
        return roundProgressService.getMyApplicationTimeline(applicationId);
    }

    @GetMapping("/eligible-drives")
    public List<PlacementDriveResponse> getEligibleDrives() {
        return applicationService.getEligibleDrives();
    }

    @GetMapping("/skills")
    public List<StudentSkillResponse> getSkills() {
        return studentSkillService.getMySkills();
    }

    @PostMapping("/skills")
    public StudentSkillResponse createSkill(@Valid @RequestBody StudentSkillCreateRequest request) {
        return studentSkillService.createSkill(request);
    }

    @PutMapping("/skills/{id}")
    public StudentSkillResponse updateSkill(@PathVariable("id") Long skillId,
                                            @Valid @RequestBody StudentSkillUpdateRequest request) {
        return studentSkillService.updateSkill(skillId, request);
    }

    @DeleteMapping("/skills/{id}")
    public void deleteSkill(@PathVariable("id") Long skillId) {
        studentSkillService.deleteSkill(skillId);
    }

    @PostMapping("/skills/from-resume")
    public List<ResumeSkillSuggestion> suggestSkillsFromResume() {
        return studentSkillService.suggestSkillsFromResume();
    }

    @PostMapping(value = "/resume", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResumeUploadResponse uploadResume(@RequestParam("file") MultipartFile file) {
        Long studentId = authenticatedStudentService.getAuthenticatedStudent().getStudentId();
        return resumeService.saveResume(studentId, file);
    }

    @GetMapping("/resume")
    public ResponseEntity<byte[]> downloadResume() {
        Long studentId = authenticatedStudentService.getAuthenticatedStudent().getStudentId();
        ResumeDownloadResponse resume = resumeService.getResume(studentId);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_PDF);
        headers.setContentDisposition(
                ContentDisposition.attachment().filename(resume.fileName()).build()
        );

        return ResponseEntity.ok()
                .headers(headers)
                .body(resume.fileData());
    }
}
