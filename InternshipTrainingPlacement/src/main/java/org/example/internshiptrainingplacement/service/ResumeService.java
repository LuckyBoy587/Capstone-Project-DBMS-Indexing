package org.example.internshiptrainingplacement.service;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.Set;
import org.example.internshiptrainingplacement.dto.ResumeDownloadResponse;
import org.example.internshiptrainingplacement.dto.ResumeUploadResponse;
import org.example.internshiptrainingplacement.entity.Student;
import org.example.internshiptrainingplacement.entity.StudentResume;
import org.example.internshiptrainingplacement.exception.BadRequestException;
import org.example.internshiptrainingplacement.exception.ResourceNotFoundException;
import org.example.internshiptrainingplacement.repository.StudentRepository;
import org.example.internshiptrainingplacement.repository.StudentResumeRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@Service
public class ResumeService {

    private static final long MAX_FILE_SIZE_BYTES = 1536L * 1024L;
    private static final Set<String> ALLOWED_MIME_TYPES = Set.of(
            "application/pdf",
            "application/msword",
            "application/vnd.openxmlformats-officedocument.wordprocessingml.document"
    );

    private final StudentRepository studentRepository;
    private final StudentResumeRepository studentResumeRepository;

    public ResumeService(StudentRepository studentRepository,
                         StudentResumeRepository studentResumeRepository) {
        this.studentRepository = studentRepository;
        this.studentResumeRepository = studentResumeRepository;
    }

    @Transactional
    public ResumeUploadResponse saveResume(Long studentId, MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BadRequestException("Resume file is required");
        }

        String contentType = file.getContentType();
        if (contentType == null || !ALLOWED_MIME_TYPES.contains(contentType)) {
            throw new BadRequestException("Only PDF, DOC, or DOCX resumes are allowed");
        }

        if (file.getSize() > MAX_FILE_SIZE_BYTES) {
            throw new BadRequestException("Resume file size must be 1.5MB or smaller");
        }

        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found"));

        StudentResume resume = studentResumeRepository.findByStudentStudentId(studentId)
                .orElseGet(StudentResume::new);

        if (resume.getStudent() == null) {
            resume.setStudent(student);
        }

        try {
            resume.setFileName(file.getOriginalFilename() != null ? file.getOriginalFilename() : "resume");
            resume.setFileType(contentType);
            resume.setFileData(file.getBytes());
            resume.setFileSize(file.getSize());
        } catch (IOException ex) {
            throw new BadRequestException("Failed to read uploaded resume file");
        }

        StudentResume saved = studentResumeRepository.save(resume);
        LocalDateTime uploadedAt = saved.getUploadedAt() != null ? saved.getUploadedAt() : LocalDateTime.now();

        return new ResumeUploadResponse(
                "Resume uploaded successfully",
                saved.getFileName(),
                saved.getFileSize(),
                uploadedAt
        );
    }

    @Transactional(readOnly = true)
    public ResumeDownloadResponse getResume(Long studentId) {
        StudentResume resume = studentResumeRepository.findByStudentStudentId(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Resume not found"));

        return new ResumeDownloadResponse(
                resume.getFileName(),
                resume.getFileType(),
                resume.getFileData(),
                resume.getFileSize(),
                resume.getUploadedAt()
        );
    }
}