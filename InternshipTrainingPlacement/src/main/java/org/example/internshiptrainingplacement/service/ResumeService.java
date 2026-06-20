package org.example.internshiptrainingplacement.service;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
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
    private static final String RESUME_DIR = "workdir/resumes/";

    public ResumeService(StudentRepository studentRepository,
                         StudentResumeRepository studentResumeRepository) {
        this.studentRepository = studentRepository;
        this.studentResumeRepository = studentResumeRepository;
        
        // Ensure resumes directory exists
        File dir = new File(RESUME_DIR);
        if (!dir.exists()) {
            dir.mkdirs();
        }
    }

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

        resume.setStudentId(studentId);
        resume.setFileName(file.getOriginalFilename() != null ? file.getOriginalFilename() : "resume");
        resume.setFileType(contentType);
        resume.setFileSize(file.getSize());
        resume.setResumeDriveUrl("https://drive.google.com/file/d/mock-student-" + studentId + "-resume/view");
        
        LocalDateTime now = LocalDateTime.now();
        if (resume.getUploadedAt() == null) {
            resume.setUploadedAt(now);
        }
        resume.setUpdatedAt(now);

        // Save binary file locally for Gemini API compatibility & local downloads
        File destFile = new File(RESUME_DIR + "resume_" + studentId + ".pdf");
        try {
            file.transferTo(destFile);
        } catch (IOException ex) {
            throw new BadRequestException("Failed to save resume file locally");
        }

        // Save resume metadata in Student document
        studentResumeRepository.save(resume);

        return new ResumeUploadResponse(
                "Resume uploaded successfully",
                resume.getFileName(),
                resume.getFileSize(),
                resume.getUploadedAt()
        );
    }

    public ResumeDownloadResponse getResume(Long studentId) {
        StudentResume resume = studentResumeRepository.findByStudentStudentId(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Resume not found"));

        // Read local file bytes if available
        byte[] fileData;
        File localFile = new File(RESUME_DIR + "resume_" + studentId + ".pdf");
        if (localFile.exists()) {
            try {
                fileData = Files.readAllBytes(localFile.toPath());
            } catch (IOException e) {
                fileData = new byte[0];
            }
        } else {
            // Fallback to simple valid mock PDF header bytes
            fileData = "%PDF-1.4\n1 0 obj\n<<\n/Type /Catalog\n/Pages 2 0 R\n>>\nendobj\n2 0 obj\n<<\n/Type /Pages\n/Kids [3 0 R]\n/Count 1\n>>\nendobj\n3 0 obj\n<<\n/Type /Page\n/Parent 2 0 R\n/MediaBox [0 0 612 792]\n/Resources << >>\n/Contents 4 0 R\n>>\nendobj\n4 0 obj\n<< /Length 0 >>\nstream\nendstream\nendobj\nxref\n0 5\n0000000000 65535 f \n0000000009 00000 n \n0000000058 00000 n \n0000000115 00000 n \n0000000212 00000 n \ntrailer\n<<\n/Size 5\n/Root 1 0 R\n>>\nstartxref\n261\n%%EOF".getBytes();
        }

        return new ResumeDownloadResponse(
                resume.getFileName(),
                resume.getFileType(),
                fileData,
                resume.getFileSize(),
                resume.getUploadedAt()
        );
    }
}