package org.example.internshiptrainingplacement.service;

import org.example.internshiptrainingplacement.dto.StudentProfileResponse;
import org.example.internshiptrainingplacement.entity.LeetCodeAccount;
import org.example.internshiptrainingplacement.entity.Student;
import org.example.internshiptrainingplacement.entity.StudentGithubAuth;
import org.example.internshiptrainingplacement.entity.StudentLocalAuth;
import org.example.internshiptrainingplacement.repository.LeetCodeAccountRepository;
import org.example.internshiptrainingplacement.repository.StudentGithubAuthRepository;
import org.example.internshiptrainingplacement.repository.StudentLocalAuthRepository;
import org.springframework.stereotype.Service;

@Service
public class StudentService {

    private final AuthenticatedStudentService authenticatedStudentService;
    private final LeetCodeAccountRepository leetCodeAccountRepository;
    private final StudentGithubAuthRepository studentGithubAuthRepository;
    private final StudentLocalAuthRepository studentLocalAuthRepository;

    public StudentService(AuthenticatedStudentService authenticatedStudentService,
                          LeetCodeAccountRepository leetCodeAccountRepository,
                          StudentGithubAuthRepository studentGithubAuthRepository,
                          StudentLocalAuthRepository studentLocalAuthRepository) {
        this.authenticatedStudentService = authenticatedStudentService;
        this.leetCodeAccountRepository = leetCodeAccountRepository;
        this.studentGithubAuthRepository = studentGithubAuthRepository;
        this.studentLocalAuthRepository = studentLocalAuthRepository;
    }

    public StudentProfileResponse getMyProfile() {
        Student student = authenticatedStudentService.getAuthenticatedStudent();
        LeetCodeAccount account = leetCodeAccountRepository.findByStudentStudentId(student.getStudentId())
                .orElse(null);

        String githubUsername = studentGithubAuthRepository.findById(student.getStudentId())
                .map(StudentGithubAuth::getGithubUsername)
                .orElse(null);

        String personalEmail = studentGithubAuthRepository.findById(student.getStudentId())
                .map(StudentGithubAuth::getEmail)
                .orElse(null);

        String collegeEmail = studentLocalAuthRepository.findById(student.getStudentId())
                .map(StudentLocalAuth::getEmail)
                .orElse(null);

        String displayEmail = collegeEmail != null ? collegeEmail : personalEmail;

        return new StudentProfileResponse(
                student.getStudentId(),
                student.getFullName(),
                displayEmail,
                collegeEmail,
                personalEmail,
                student.getPhone(),
                student.getCollegeRollNo(),
                student.getDepartment(),
                student.getYearOfStudy(),
                student.getGraduationYear(),
                student.getCgpa(),
                student.getOnboardingStatus(),
                githubUsername,
                githubUsername != null ? "https://github.com/" + githubUsername : null,
                account != null ? account.getLeetcodeUsername() : null,
                account != null ? "https://leetcode.com/u/" + account.getLeetcodeUsername() + "/" : null,
                account != null ? account.getIsVerified() : null,
                account != null ? account.getLastSyncedAt() : null
        );
    }
}

