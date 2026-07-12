package org.example.internshiptrainingplacement.service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.example.internshiptrainingplacement.dto.ResumeDownloadResponse;
import org.example.internshiptrainingplacement.dto.ResumeSkillSuggestion;
import org.example.internshiptrainingplacement.dto.StudentSkillCreateRequest;
import org.example.internshiptrainingplacement.dto.StudentSkillResponse;
import org.example.internshiptrainingplacement.dto.StudentSkillUpdateRequest;
import org.example.internshiptrainingplacement.entity.Student;
import org.example.internshiptrainingplacement.entity.StudentSkill;
import org.example.internshiptrainingplacement.exception.BadRequestException;
import org.example.internshiptrainingplacement.exception.ResourceNotFoundException;
import org.example.internshiptrainingplacement.exception.TooManyRequestsException;
import org.example.internshiptrainingplacement.repository.StudentSkillRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class StudentSkillService {

    private static final Logger log = LoggerFactory.getLogger(StudentSkillService.class);
    private static final DateTimeFormatter RATE_LIMIT_FORMATTER = DateTimeFormatter.ofPattern("hh:mm a");

    @Value("${app.gemini.disable-rate-limit:false}")
    private boolean disableGeminiRateLimit;

    private final Map<Long, LocalDateTime> lastResumeExtractionByStudent = new ConcurrentHashMap<>();

    private final AuthenticatedStudentService authenticatedStudentService;
    private final StudentSkillRepository studentSkillRepository;
    private final ReadinessService readinessService;
    private final ResumeParserService resumeParserService;
    private final ResumeService resumeService;

    public StudentSkillService(AuthenticatedStudentService authenticatedStudentService,
                               StudentSkillRepository studentSkillRepository,
                               ReadinessService readinessService,
                               ResumeParserService resumeParserService,
                               ResumeService resumeService) {
        this.authenticatedStudentService = authenticatedStudentService;
        this.studentSkillRepository = studentSkillRepository;
        this.readinessService = readinessService;
        this.resumeParserService = resumeParserService;
        this.resumeService = resumeService;
    }

    @Transactional(readOnly = true)
    public List<StudentSkillResponse> getMySkills() {
        Student student = authenticatedStudentService.getAuthenticatedStudent();
        return studentSkillRepository.findByStudentStudentIdOrderByUpdatedAtDescSkillIdDesc(student.getStudentId())
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public StudentSkillResponse createSkill(StudentSkillCreateRequest request) {
        System.out.println("Creating a skill");
        Student student = authenticatedStudentService.getAuthenticatedStudent();
        if (studentSkillRepository.existsByStudentStudentIdAndSkillNameIgnoreCase(student.getStudentId(), request.skillName().trim())) {
            throw new BadRequestException("Skill already exists for this student");
        }

        StudentSkill skill = new StudentSkill();
        skill.setStudent(student);
        skill.setSkillName(request.skillName().trim());
        skill.setCategory(request.category().trim());
        skill.setProficiencyLevel(request.proficiencyLevel());
        skill.setIsVerified(Boolean.FALSE);
        skill.setSource("self_reported");

        StudentSkill saved = studentSkillRepository.save(skill);
        readinessService.recalculateForStudent(student);
        return toResponse(saved);
    }

    @Transactional
    public StudentSkillResponse updateSkill(Long skillId, StudentSkillUpdateRequest request) {
        Student student = authenticatedStudentService.getAuthenticatedStudent();
        StudentSkill skill = studentSkillRepository.findBySkillIdAndStudentStudentId(skillId, student.getStudentId())
                .orElseThrow(() -> new ResourceNotFoundException("Skill not found"));

        skill.setProficiencyLevel(request.proficiencyLevel());
        StudentSkill saved = studentSkillRepository.save(skill);
        readinessService.recalculateForStudent(student);
        return toResponse(saved);
    }

    @Transactional
    public void deleteSkill(Long skillId) {
        Student student = authenticatedStudentService.getAuthenticatedStudent();
        StudentSkill skill = studentSkillRepository.findBySkillIdAndStudentStudentId(skillId, student.getStudentId())
                .orElseThrow(() -> new ResourceNotFoundException("Skill not found"));

        studentSkillRepository.delete(skill);
        readinessService.recalculateForStudent(student);
    }

    @Transactional(readOnly = true)
    public List<ResumeSkillSuggestion> suggestSkillsFromResume() {
        log.info("[SkillService] suggestSkillsFromResume called");
        Student student = authenticatedStudentService.getAuthenticatedStudent();
        log.info("[SkillService] Authenticated student id={}", student.getStudentId());

        enforceGeminiRateLimit(student.getStudentId());

        ResumeDownloadResponse resume = resumeService.getResume(student.getStudentId(), false);
        log.info("[SkillService] Resume metadata fetched — fileName={}, resumeDriveUrl={}",
                resume.fileName(), resume.resumeDriveUrl());

        if (resume.resumeDriveUrl() == null || resume.resumeDriveUrl().trim().isEmpty()) {
            throw new BadRequestException("Please set your public resume URL before extracting skills.");
        }

        List<ResumeSkillSuggestion> suggestions = resumeParserService.extractSkillsFromResume(resume.resumeDriveUrl());
        log.info("[SkillService] Parser returned {} suggestions", suggestions.size());

        lastResumeExtractionByStudent.put(student.getStudentId(), LocalDateTime.now());
        return suggestions;
    }

    private void enforceGeminiRateLimit(Long studentId) {
        if (disableGeminiRateLimit) {
            log.warn("[SkillService] DEV FLAG: Gemini rate limit disabled (app.gemini.disable-rate-limit=true)");
            return;
        }
        LocalDateTime lastUsed = lastResumeExtractionByStudent.get(studentId);
        if (lastUsed == null) {
            return;
        }
        LocalDateTime nextAllowed = lastUsed.plusHours(1);
        if (LocalDateTime.now().isBefore(nextAllowed)) {
            log.warn("[SkillService] Rate limit exceeded for studentId={}. Next allowed at {}", studentId, nextAllowed);
            throw new TooManyRequestsException("Resume skill extraction is available once per hour. Try again at " + nextAllowed.format(RATE_LIMIT_FORMATTER) + ".");
        }
    }

    private StudentSkillResponse toResponse(StudentSkill skill) {
        return new StudentSkillResponse(
                skill.getSkillId(),
                skill.getSkillName(),
                skill.getCategory(),
                skill.getProficiencyLevel(),
                skill.getIsVerified(),
                skill.getSource(),
                skill.getUpdatedAt()
        );
    }
}
