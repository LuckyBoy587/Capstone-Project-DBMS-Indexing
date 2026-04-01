package org.example.internshiptrainingplacement.service;

import org.example.internshiptrainingplacement.dto.StudentProfileResponse;
import org.example.internshiptrainingplacement.entity.LeetCodeAccount;
import org.example.internshiptrainingplacement.entity.Student;
import org.example.internshiptrainingplacement.entity.StudentCollegeEmailAuth;
import org.example.internshiptrainingplacement.entity.StudentGithubAuth;
import org.example.internshiptrainingplacement.repository.LeetCodeAccountRepository;
import org.example.internshiptrainingplacement.repository.StudentCollegeEmailAuthRepository;
import org.example.internshiptrainingplacement.repository.StudentGithubAuthRepository;
import org.springframework.stereotype.Service;

@Service
public class StudentService {

    private final AuthenticatedStudentService authenticatedStudentService;
    private final LeetCodeAccountRepository leetCodeAccountRepository;
    private final StudentGithubAuthRepository studentGithubAuthRepository;
    private final StudentCollegeEmailAuthRepository studentCollegeEmailAuthRepository;
        private final DepartmentCatalogService departmentCatalogService;

    public StudentService(AuthenticatedStudentService authenticatedStudentService,
                          LeetCodeAccountRepository leetCodeAccountRepository,
                          StudentGithubAuthRepository studentGithubAuthRepository,
                          StudentCollegeEmailAuthRepository studentCollegeEmailAuthRepository,
                          DepartmentCatalogService departmentCatalogService) {
        this.authenticatedStudentService = authenticatedStudentService;
        this.leetCodeAccountRepository = leetCodeAccountRepository;
        this.studentGithubAuthRepository = studentGithubAuthRepository;
        this.studentCollegeEmailAuthRepository = studentCollegeEmailAuthRepository;
        this.departmentCatalogService = departmentCatalogService;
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

        String collegeEmail = studentCollegeEmailAuthRepository.findById(student.getStudentId())
                .map(StudentCollegeEmailAuth::getCollegeEmail)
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
                departmentCatalogService.displayNameFor(student.getDepartment()),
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
