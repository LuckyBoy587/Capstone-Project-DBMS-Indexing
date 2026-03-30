package org.example.internshiptrainingplacement.service;

import java.util.List;
import org.example.internshiptrainingplacement.dto.ResumeDownloadResponse;
import org.example.internshiptrainingplacement.dto.ResumeSkillSuggestion;
import org.example.internshiptrainingplacement.dto.StudentSkillCreateRequest;
import org.example.internshiptrainingplacement.dto.StudentSkillResponse;
import org.example.internshiptrainingplacement.dto.StudentSkillUpdateRequest;
import org.example.internshiptrainingplacement.entity.Student;
import org.example.internshiptrainingplacement.entity.StudentSkill;
import org.example.internshiptrainingplacement.exception.BadRequestException;
import org.example.internshiptrainingplacement.exception.ResourceNotFoundException;
import org.example.internshiptrainingplacement.repository.StudentSkillRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class StudentSkillService {

    private final AuthenticatedStudentService authenticatedStudentService;
    private final StudentSkillRepository studentSkillRepository;
    private final ReadinessService readinessService;
    private final GeminiService geminiService;
    private final ResumeService resumeService;

    public StudentSkillService(AuthenticatedStudentService authenticatedStudentService,
                               StudentSkillRepository studentSkillRepository,
                               ReadinessService readinessService,
                               GeminiService geminiService,
                               ResumeService resumeService) {
        this.authenticatedStudentService = authenticatedStudentService;
        this.studentSkillRepository = studentSkillRepository;
        this.readinessService = readinessService;
        this.geminiService = geminiService;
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
        Student student = authenticatedStudentService.getAuthenticatedStudent();
        ResumeDownloadResponse resume = resumeService.getResume(student.getStudentId());
        return geminiService.extractSkillsFromResume(resume.fileData(), resume.fileType());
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
