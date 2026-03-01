package org.example.internshiptrainingplacement.service;

import org.example.internshiptrainingplacement.dto.StudentProfileResponse;
import org.example.internshiptrainingplacement.entity.LeetCodeAccount;
import org.example.internshiptrainingplacement.entity.Student;
import org.example.internshiptrainingplacement.repository.LeetCodeAccountRepository;
import org.springframework.stereotype.Service;

@Service
public class StudentService {

    private final AuthenticatedStudentService authenticatedStudentService;
    private final LeetCodeAccountRepository leetCodeAccountRepository;

    public StudentService(AuthenticatedStudentService authenticatedStudentService,
                          LeetCodeAccountRepository leetCodeAccountRepository) {
        this.authenticatedStudentService = authenticatedStudentService;
        this.leetCodeAccountRepository = leetCodeAccountRepository;
    }

    public StudentProfileResponse getMyProfile() {
        Student student = authenticatedStudentService.getAuthenticatedStudent();
        LeetCodeAccount account = leetCodeAccountRepository.findByStudentStudentId(student.getStudentId())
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
                student.getOnboardingStatus(),
                account != null ? account.getLeetcodeUsername() : null,
                account != null ? account.getProfileUrl() : null,
                account != null ? account.getIsVerified() : null,
                account != null ? account.getLastSyncedAt() : null
        );
    }
}

