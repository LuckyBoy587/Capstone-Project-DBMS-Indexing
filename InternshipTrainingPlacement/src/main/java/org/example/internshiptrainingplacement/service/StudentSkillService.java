package org.example.internshiptrainingplacement.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.internshiptrainingplacement.dto.*;
import org.example.internshiptrainingplacement.entity.Student;
import org.example.internshiptrainingplacement.entity.StudentResume;
import org.example.internshiptrainingplacement.entity.StudentSkill;
import org.example.internshiptrainingplacement.entity.StudentVector;
import org.example.internshiptrainingplacement.exception.BadRequestException;
import org.example.internshiptrainingplacement.exception.ResourceNotFoundException;
import org.example.internshiptrainingplacement.exception.TooManyRequestsException;
import org.example.internshiptrainingplacement.repository.StudentResumeRepository;
import org.example.internshiptrainingplacement.repository.StudentSkillRepository;
import org.example.internshiptrainingplacement.repository.StudentVectorRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class StudentSkillService {

    private static final Logger log = LoggerFactory.getLogger(StudentSkillService.class);
    private static final DateTimeFormatter RATE_LIMIT_FORMATTER = DateTimeFormatter.ofPattern("hh:mm a");
    private final Map<Long, LocalDateTime> lastResumeExtractionByStudent = new ConcurrentHashMap<>();
    private final AuthenticatedStudentService authenticatedStudentService;
    private final StudentSkillRepository studentSkillRepository;
    private final StudentResumeRepository studentResumeRepository;
    private final StudentVectorRepository studentVectorRepository;
    private final ReadinessService readinessService;
    private final ResumeParserService resumeParserService;
    private final ResumeService resumeService;
    private final EmbeddingService embeddingService;
    @Value("${app.gemini.disable-rate-limit:false}")
    private boolean disableGeminiRateLimit;

    public StudentSkillService(AuthenticatedStudentService authenticatedStudentService,
                               StudentSkillRepository studentSkillRepository,
                               StudentResumeRepository studentResumeRepository,
                               StudentVectorRepository studentVectorRepository,
                               ReadinessService readinessService,
                               ResumeParserService resumeParserService,
                               ResumeService resumeService,
                               EmbeddingService embeddingService) {
        this.authenticatedStudentService = authenticatedStudentService;
        this.studentSkillRepository = studentSkillRepository;
        this.studentResumeRepository = studentResumeRepository;
        this.studentVectorRepository = studentVectorRepository;
        this.readinessService = readinessService;
        this.resumeParserService = resumeParserService;
        this.resumeService = resumeService;
        this.embeddingService = embeddingService;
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

    @Transactional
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

        ResumeParserService.ResumeParseResult parseResult = resumeParserService.parseResumeFull(resume.resumeDriveUrl());
        log.info("[SkillService] Parser returned {} suggestions", parseResult.suggestions().size());

        // 1. Save parsed JSON payload to StudentResume
        StudentResume studentResume = studentResumeRepository.findByStudentStudentId(student.getStudentId()).orElse(null);
        if (studentResume != null && parseResult.rawJson() != null) {
            studentResume.setParsedResumeJson(parseResult.rawJson());
            studentResumeRepository.save(studentResume);
        }

        // 1.5. Save suggested skills to StudentSkillRepository
        try {
            ObjectMapper mapper = new ObjectMapper();
            JsonNode rootNode = mapper.readTree(parseResult.rawJson());
            JsonNode parsedResumeNode = rootNode.get("parsed_resume");

            boolean updatedAny = false;

            // Extract from parsed_resume.skills if present
            if (parsedResumeNode != null && parsedResumeNode.has("skills")) {
                JsonNode skillsNode = parsedResumeNode.get("skills");
                if (skillsNode.isArray()) {
                    for (JsonNode skillNode : skillsNode) {
                        String skillName = skillNode.asText().trim();
                        if (!skillName.isEmpty() && !studentSkillRepository.existsByStudentStudentIdAndSkillNameIgnoreCase(student.getStudentId(), skillName)) {
                            String category = "Technical";
                            int proficiency = 1;

                            // Try to match with suggestion catalog mapping for metadata
                            if (parseResult.suggestions() != null) {
                                for (ResumeSkillSuggestion sug : parseResult.suggestions()) {
                                    if (sug.skillName().equalsIgnoreCase(skillName)) {
                                        category = sug.category();
                                        proficiency = sug.proficiencyLevel();
                                        break;
                                    }
                                }
                            }

                            StudentSkill skill = new StudentSkill();
                            skill.setStudent(student);
                            skill.setSkillName(skillName);
                            skill.setCategory(category);
                            skill.setProficiencyLevel(proficiency);
                            skill.setIsVerified(Boolean.FALSE);
                            skill.setSource("resume");
                            skill.setUpdatedAt(LocalDateTime.now());
                            studentSkillRepository.save(skill);
                            updatedAny = true;
                        }
                    }
                }
            }

            // Extract other matched suggestions just in case they're not in parsed_resume.skills
            if (parseResult.suggestions() != null) {
                for (ResumeSkillSuggestion suggestion : parseResult.suggestions()) {
                    if (suggestion.skillName() != null && !suggestion.skillName().trim().isEmpty()) {
                        String skillName = suggestion.skillName().trim();
                        if (!studentSkillRepository.existsByStudentStudentIdAndSkillNameIgnoreCase(student.getStudentId(), skillName)) {
                            StudentSkill skill = new StudentSkill();
                            skill.setStudent(student);
                            skill.setSkillName(skillName);
                            skill.setCategory(suggestion.category() != null ? suggestion.category().trim() : "Technical");
                            skill.setProficiencyLevel(suggestion.proficiencyLevel() != null ? suggestion.proficiencyLevel() : 1);
                            skill.setIsVerified(Boolean.FALSE);
                            skill.setSource("resume");
                            skill.setUpdatedAt(LocalDateTime.now());
                            studentSkillRepository.save(skill);
                            updatedAny = true;
                        }
                    }
                }
            }

            if (updatedAny) {
                readinessService.recalculateForStudent(student);
            }
        } catch (Exception e) {
            log.error("[SkillService] Failed to parse and save skills from rawJson", e);
        }

        // 2. Generate and save StudentVector using pgvector
        try {
            ObjectMapper mapper = new ObjectMapper();
            JsonNode rootNode = mapper.readTree(parseResult.rawJson());
            JsonNode embeddingNode = rootNode.get("embedding");
            JsonNode embeddingTextNode = rootNode.get("embedding_text");

            float[] embedding = null;
            String embeddingText = "";

            if (embeddingNode != null && embeddingNode.isArray()) {
                embedding = new float[embeddingNode.size()];
                for (int i = 0; i < embeddingNode.size(); i++) {
                    embedding[i] = (float) embeddingNode.get(i).asDouble();
                }
            }
            if (embeddingTextNode != null) {
                embeddingText = embeddingTextNode.asText();
            }

            if (embedding != null && embedding.length > 0 && !embeddingText.isEmpty()) {
                final String finalEmbeddingText = embeddingText;
                final float[] finalEmbedding = embedding;
                StudentVector studentVector = studentVectorRepository.findById(student.getStudentId())
                        .orElseGet(() -> new StudentVector(student, finalEmbeddingText, finalEmbedding));
                studentVector.setEmbeddingText(embeddingText);
                studentVector.setEmbedding(embedding);
                studentVector.setUpdatedAt(LocalDateTime.now());
                studentVectorRepository.save(studentVector);
                log.info("[SkillService] Successfully saved parsed StudentVector directly from JSON for studentId={}", student.getStudentId());
            } else {
                List<String> studentSkillNames = studentSkillRepository.findByStudentStudentIdOrderByUpdatedAtDescSkillIdDesc(student.getStudentId())
                        .stream().map(StudentSkill::getSkillName).toList();
                String generatedEmbeddingText = resumeParserService.constructResumeEmbeddingText(parseResult.response(), studentSkillNames);
                if (!generatedEmbeddingText.isEmpty()) {
                    float[] generatedEmbedding = embeddingService.generateEmbedding(generatedEmbeddingText);
                    StudentVector studentVector = studentVectorRepository.findById(student.getStudentId())
                            .orElseGet(() -> new StudentVector(student, generatedEmbeddingText, generatedEmbedding));
                    studentVector.setEmbeddingText(generatedEmbeddingText);
                    studentVector.setEmbedding(generatedEmbedding);
                    studentVector.setUpdatedAt(LocalDateTime.now());
                    studentVectorRepository.save(studentVector);
                    log.info("[SkillService] Successfully generated and stored StudentVector for studentId={}", student.getStudentId());
                }
            }
        } catch (Exception e) {
            log.error("[SkillService] Failed to generate/store StudentVector for studentId={}: {}", student.getStudentId(), e.getMessage());
        }

        lastResumeExtractionByStudent.put(student.getStudentId(), LocalDateTime.now());
        return parseResult.suggestions();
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
