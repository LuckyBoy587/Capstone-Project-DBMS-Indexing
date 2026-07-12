package org.example.internshiptrainingplacement.service;

import java.time.LocalDateTime;
import org.example.internshiptrainingplacement.dto.ResumeDownloadResponse;
import org.example.internshiptrainingplacement.dto.ResumeUploadResponse;
import org.example.internshiptrainingplacement.entity.Student;
import org.example.internshiptrainingplacement.entity.StudentResume;
import org.example.internshiptrainingplacement.exception.BadRequestException;
import org.example.internshiptrainingplacement.exception.ResourceNotFoundException;
import org.example.internshiptrainingplacement.repository.StudentRepository;
import org.example.internshiptrainingplacement.repository.StudentResumeRepository;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
public class ResumeService {

    private final StudentRepository studentRepository;
    private final StudentResumeRepository studentResumeRepository;

    public ResumeService(StudentRepository studentRepository,
                         StudentResumeRepository studentResumeRepository) {
        this.studentRepository = studentRepository;
        this.studentResumeRepository = studentResumeRepository;
    }

    public ResumeUploadResponse saveResume(Long studentId, String resumeDriveUrl) {
        if (resumeDriveUrl == null || resumeDriveUrl.trim().isEmpty()) {
            throw new BadRequestException("Resume drive URL is required");
        }

        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found"));

        StudentResume resume = studentResumeRepository.findByStudentStudentId(studentId)
                .orElseGet(() -> {
                    StudentResume r = new StudentResume();
                    r.setStudent(student);
                    return r;
                });

        if (resume.getStudent() == null) {
            resume.setStudent(student);
        }
        resume.setFileName("Google Drive Resume");
        resume.setFileType("application/pdf");
        resume.setFileSize(0L);
        resume.setResumeDriveUrl(resumeDriveUrl);
        
        LocalDateTime now = LocalDateTime.now();
        if (resume.getUploadedAt() == null) {
            resume.setUploadedAt(now);
        }
        resume.setUpdatedAt(now);

        // Save resume metadata in Student document
        studentResumeRepository.save(resume);

        return new ResumeUploadResponse(
                "Resume URL saved successfully",
                resume.getFileName(),
                resume.getResumeDriveUrl(),
                resume.getUploadedAt()
        );
    }

    public ResumeDownloadResponse getResume(Long studentId) {
        return getResume(studentId, false);
    }

    public ResumeDownloadResponse getResume(Long studentId, boolean downloadBytes) {
        StudentResume resume = studentResumeRepository.findByStudentStudentId(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Resume not found"));

        byte[] fileData = null;
        if (downloadBytes) {
            fileData = downloadPublicDriveFile(resume.getResumeDriveUrl());
        }

        return new ResumeDownloadResponse(
                resume.getFileName(),
                resume.getFileType(),
                fileData,
                resume.getFileSize(),
                resume.getUploadedAt(),
                resume.getResumeDriveUrl()
        );
    }

    public byte[] downloadPublicDriveFile(String driveUrl) {
        if (driveUrl == null || driveUrl.trim().isEmpty()) {
            return null;
        }
        try {
            String fileId = null;
            if (driveUrl.contains("/document/d/")) {
                int start = driveUrl.indexOf("/document/d/") + "/document/d/".length();
                int end = driveUrl.indexOf("/", start);
                if (end == -1) {
                    end = driveUrl.indexOf("?", start);
                }
                fileId = (end == -1) ? driveUrl.substring(start) : driveUrl.substring(start, end);
                
                String downloadUrl = "https://docs.google.com/document/d/" + fileId + "/export?format=pdf";
                RestTemplate restTemplate = new RestTemplate();
                return restTemplate.getForObject(downloadUrl, byte[].class);
            } else {
                if (driveUrl.contains("/file/d/")) {
                    int start = driveUrl.indexOf("/file/d/") + "/file/d/".length();
                    int end = driveUrl.indexOf("/", start);
                    if (end == -1) {
                        end = driveUrl.indexOf("?", start);
                    }
                    fileId = (end == -1) ? driveUrl.substring(start) : driveUrl.substring(start, end);
                } else if (driveUrl.contains("id=")) {
                    int start = driveUrl.indexOf("id=") + "id=".length();
                    int end = driveUrl.indexOf("&", start);
                    fileId = (end == -1) ? driveUrl.substring(start) : driveUrl.substring(start, end);
                }

                if (fileId != null) {
                    String downloadUrl = "https://drive.google.com/uc?export=download&id=" + fileId;
                    RestTemplate restTemplate = new RestTemplate();
                    return restTemplate.getForObject(downloadUrl, byte[].class);
                }
            }
        } catch (Exception e) {
            System.err.println("Failed to download public drive file: " + e.getMessage());
        }
        return null;
    }
}