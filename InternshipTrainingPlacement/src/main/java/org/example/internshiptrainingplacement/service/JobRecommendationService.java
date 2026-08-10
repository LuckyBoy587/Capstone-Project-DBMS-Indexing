package org.example.internshiptrainingplacement.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.internshiptrainingplacement.dto.BatchVectorizationResponse;
import org.example.internshiptrainingplacement.dto.JobRecommendationResponse;
import org.example.internshiptrainingplacement.dto.JobSimilarityProjection;
import org.example.internshiptrainingplacement.entity.PlacementDrive;
import org.example.internshiptrainingplacement.entity.JobVector;
import org.example.internshiptrainingplacement.entity.Student;
import org.example.internshiptrainingplacement.entity.StudentJobRecommendation;
import org.example.internshiptrainingplacement.entity.StudentResume;
import org.example.internshiptrainingplacement.entity.StudentSkill;
import org.example.internshiptrainingplacement.entity.StudentVector;
import org.example.internshiptrainingplacement.repository.JobVectorRepository;
import org.example.internshiptrainingplacement.repository.PlacementDriveRepository;
import org.example.internshiptrainingplacement.repository.StudentJobRecommendationRepository;
import org.example.internshiptrainingplacement.repository.StudentRepository;
import org.example.internshiptrainingplacement.repository.StudentResumeRepository;
import org.example.internshiptrainingplacement.repository.StudentVectorRepository;
import org.example.internshiptrainingplacement.repository.StudentSkillRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class JobRecommendationService {

    private static final Logger log = LoggerFactory.getLogger(JobRecommendationService.class);

    private final AuthenticatedStudentService authenticatedStudentService;
    private final JobVectorRepository jobVectorRepository;
    private final StudentJobRecommendationRepository recommendationRepository;
    private final PlacementDriveRepository driveRepository;
    private final StudentResumeRepository studentResumeRepository;
    private final StudentVectorRepository studentVectorRepository;
    private final StudentSkillRepository studentSkillRepository;
    private final StudentRepository studentRepository;
    private final ResumeParserService resumeParserService;
    private final EmbeddingService embeddingService;
    private final ObjectMapper objectMapper;

    public JobRecommendationService(AuthenticatedStudentService authenticatedStudentService,
                                  JobVectorRepository jobVectorRepository,
                                  StudentJobRecommendationRepository recommendationRepository,
                                  PlacementDriveRepository driveRepository,
                                  StudentResumeRepository studentResumeRepository,
                                  StudentVectorRepository studentVectorRepository,
                                  StudentSkillRepository studentSkillRepository,
                                  StudentRepository studentRepository,
                                  ResumeParserService resumeParserService,
                                  EmbeddingService embeddingService,
                                  ObjectMapper objectMapper) {
        this.authenticatedStudentService = authenticatedStudentService;
        this.jobVectorRepository = jobVectorRepository;
        this.recommendationRepository = recommendationRepository;
        this.driveRepository = driveRepository;
        this.studentResumeRepository = studentResumeRepository;
        this.studentVectorRepository = studentVectorRepository;
        this.studentSkillRepository = studentSkillRepository;
        this.studentRepository = studentRepository;
        this.resumeParserService = resumeParserService;
        this.embeddingService = embeddingService;
        this.objectMapper = objectMapper;
    }

    @Transactional
    public List<JobRecommendationResponse> getRecommendationsForCurrentStudent(int limit) {
        Student student = authenticatedStudentService.getAuthenticatedStudent();
        Double cgpa = student.getCgpa() != null ? student.getCgpa().doubleValue() : 0.0;

        List<JobSimilarityProjection> rawMatches = jobVectorRepository.findTopMatchingJobsForStudent(
                student.getStudentId(),
                cgpa,
                limit
        );

        List<JobRecommendationResponse> responses = new ArrayList<>();

        for (JobSimilarityProjection match : rawMatches) {
            double simScore = match.getSimilarityScore() != null ? Math.max(0.0, match.getSimilarityScore()) : 0.0;
            double cgpaRatio = Math.min(cgpa / 10.0, 1.0);
            double overallFit = (simScore * 70.0) + (cgpaRatio * 30.0);

            double formattedSim = Math.round(simScore * 100.0) / 100.0;
            double formattedFit = Math.round(overallFit * 10.0) / 10.0;

            responses.add(new JobRecommendationResponse(
                    match.getDriveId(),
                    match.getTitle(),
                    match.getJobRole(),
                    match.getLocation(),
                    formattedSim,
                    formattedFit
            ));

            // Persist or update cached recommendation entity
            try {
                PlacementDrive drive = driveRepository.findById(match.getDriveId()).orElse(null);
                if (drive != null) {
                    StudentJobRecommendation rec = recommendationRepository
                            .findByStudentStudentIdAndDriveDriveId(student.getStudentId(), drive.getDriveId())
                            .orElseGet(() -> new StudentJobRecommendation(student, drive, formattedSim, formattedSim * 100.0, formattedFit));
                    rec.setSimilarityScore(formattedSim);
                    rec.setSkillMatchPercentage(formattedSim * 100.0);
                    rec.setOverallFitScore(formattedFit);
                    rec.setCalculatedAt(LocalDateTime.now());
                    recommendationRepository.save(rec);
                }
            } catch (Exception e) {
                log.warn("[JobRecommendationService] Failed to cache recommendation entity: {}", e.getMessage());
            }
        }

        return responses;
    }

    @Transactional
    public BatchVectorizationResponse backfillMissingStudentVectors() {
        List<StudentResume> pendingResumes = studentResumeRepository.findResumesWithoutVector();
        int totalFound = pendingResumes.size();
        int successCount = 0;
        int failedCount = 0;

        log.info("[JobRecommendationService] Found {} student resumes pending vectorization", totalFound);

        for (StudentResume resume : pendingResumes) {
            try {
                Student student = resume.getStudent();
                if (student == null && resume.getStudentId() != null) {
                    student = studentRepository.findById(resume.getStudentId()).orElse(null);
                }
                if (student == null) {
                    failedCount++;
                    continue;
                }

                ResumeParserService.ResumeParserResponse parsedResponse = null;

                if (resume.getParsedResumeJson() != null && !resume.getParsedResumeJson().trim().isEmpty()) {
                    try {
                        parsedResponse = objectMapper.readValue(resume.getParsedResumeJson(), ResumeParserService.ResumeParserResponse.class);
                    } catch (Exception ex) {
                        log.warn("Failed to parse cached JSON for studentId={}, re-parsing from URL", resume.getStudentId());
                    }
                }

                if (parsedResponse == null && resume.getResumeDriveUrl() != null && !resume.getResumeDriveUrl().trim().isEmpty()) {
                    ResumeParserService.ResumeParseResult parseResult = resumeParserService.parseResumeFull(resume.getResumeDriveUrl());
                    parsedResponse = parseResult.response();
                    if (parseResult.rawJson() != null) {
                        resume.setParsedResumeJson(parseResult.rawJson());
                        studentResumeRepository.save(resume);
                    }
                }

                if (parsedResponse != null) {
                    List<String> studentSkillNames = studentSkillRepository
                            .findByStudentStudentIdOrderByUpdatedAtDescSkillIdDesc(student.getStudentId())
                            .stream().map(StudentSkill::getSkillName).toList();

                    String embeddingText = resumeParserService.constructResumeEmbeddingText(parsedResponse, studentSkillNames);
                    if (!embeddingText.isEmpty()) {
                        float[] embedding = embeddingService.generateEmbedding(embeddingText);
                        StudentVector studentVector = new StudentVector(student, embeddingText, embedding);
                        studentVectorRepository.save(studentVector);
                        successCount++;
                        log.info("[JobRecommendationService] Successfully backfilled vector for studentId={}", student.getStudentId());
                    } else {
                        failedCount++;
                    }
                } else {
                    failedCount++;
                }
            } catch (Exception e) {
                log.error("[JobRecommendationService] Failed to backfill vector for studentId={}: {}", resume.getStudentId(), e.getMessage());
                failedCount++;
            }
        }

        String message = String.format("Processed %d pending resumes: %d vectorized successfully, %d failed.", totalFound, successCount, failedCount);
        return new BatchVectorizationResponse(totalFound, successCount, failedCount, message);
    }

    @Transactional
    public BatchVectorizationResponse recreateAllJobVectors() {
        List<PlacementDrive> drives = driveRepository.findAll();
        int totalFound = drives.size();
        int successCount = 0;
        int failedCount = 0;

        log.info("[JobRecommendationService] Recreating vectors for all {} placement drives", totalFound);

        for (PlacementDrive drive : drives) {
            try {
                StringBuilder sb = new StringBuilder();
                sb.append("Job Title: ").append(drive.getTitle() != null ? drive.getTitle() : "").append("\n");
                sb.append("Role: ").append(drive.getJobRole() != null ? drive.getJobRole() : "").append("\n");
                if (drive.getDescription() != null) {
                    sb.append("Description: ").append(drive.getDescription()).append("\n");
                }
                if (drive.getCompanyExpectations() != null) {
                    sb.append("Expectations: ").append(drive.getCompanyExpectations()).append("\n");
                }
                String skills = drive.getRequiredSkills();
                if (skills == null || skills.isBlank()) {
                    skills = drive.getRequiredSkillsCsv();
                }
                if (skills != null && !skills.isBlank()) {
                    sb.append("Required Skills: ").append(skills).append("\n");
                }
                if (drive.getAllowedDepartmentsCsv() != null) {
                    sb.append("Allowed Departments: ").append(drive.getAllowedDepartmentsCsv()).append("\n");
                }

                String embeddingText = sb.toString().trim();
                if (!embeddingText.isEmpty()) {
                    float[] embedding = embeddingService.generateEmbedding(embeddingText);
                    JobVector jobVector = jobVectorRepository.findById(drive.getDriveId())
                            .orElseGet(() -> new JobVector(drive, embeddingText, embedding));
                    jobVector.setEmbeddingText(embeddingText);
                    jobVector.setEmbedding(embedding);
                    jobVector.setUpdatedAt(LocalDateTime.now());
                    jobVectorRepository.save(jobVector);
                    successCount++;
                } else {
                    failedCount++;
                }
            } catch (Exception e) {
                log.error("[JobRecommendationService] Failed to recreate vector for driveId={}: {}", drive.getDriveId(), e.getMessage());
                failedCount++;
            }
        }

        String message = String.format("Recreated vectors for %d drives: %d succeeded, %d failed.", totalFound, successCount, failedCount);
        return new BatchVectorizationResponse(totalFound, successCount, failedCount, message);
    }
}
