package org.example.internshiptrainingplacement.service;

import org.example.internshiptrainingplacement.dto.StudentProfileResponse;
import org.example.internshiptrainingplacement.entity.CodingPlatformAccount;
import org.example.internshiptrainingplacement.entity.Student;
import org.example.internshiptrainingplacement.repository.CodingPlatformAccountRepository;
import org.springframework.stereotype.Service;

@Service
public class StudentService {

    private final AuthenticatedStudentService authenticatedStudentService;
    private final CodingPlatformAccountRepository codingPlatformAccountRepository;

    public StudentService(AuthenticatedStudentService authenticatedStudentService,
                          CodingPlatformAccountRepository codingPlatformAccountRepository) {
        this.authenticatedStudentService = authenticatedStudentService;
        this.codingPlatformAccountRepository = codingPlatformAccountRepository;
    }

    public StudentProfileResponse getMyProfile() {
        Student student = authenticatedStudentService.getAuthenticatedStudent();
        CodingPlatformAccount account = codingPlatformAccountRepository.findByStudentStudentId(student.getStudentId())
                .orElse(null);

        return new StudentProfileResponse(
                student.getStudentId(),
                student.getFullName(),
                student.getEmail(),
                student.getPhone(),
                student.getCollegeRollNo(),
                student.getDepartment(),
                student.getYearOfStudy(),
                student.getGraduationYear(),
                student.getCgpa(),
                account != null ? account.getLeetcodeUsername() : null,
                account != null ? account.getProfileUrl() : null,
                account != null ? account.getIsVerified() : null,
                account != null ? account.getLastSyncedAt() : null
        );
    }
}