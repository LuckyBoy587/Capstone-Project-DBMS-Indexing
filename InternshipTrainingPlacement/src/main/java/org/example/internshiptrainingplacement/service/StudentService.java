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

import org.example.internshiptrainingplacement.entity.ClassSection;
import org.example.internshiptrainingplacement.exception.BadRequestException;
import org.example.internshiptrainingplacement.repository.StudentRepository;
import org.springframework.transaction.annotation.Transactional;
import java.util.Locale;

@Service
public class StudentService {

    private final AuthenticatedStudentService authenticatedStudentService;
    private final LeetCodeAccountRepository leetCodeAccountRepository;
    private final StudentGithubAuthRepository studentGithubAuthRepository;
    private final StudentCollegeEmailAuthRepository studentCollegeEmailAuthRepository;
    private final DepartmentCatalogService departmentCatalogService;
    private final StudentRepository studentRepository;
    private final ClassSectionService classSectionService;

    public StudentService(AuthenticatedStudentService authenticatedStudentService,
                          LeetCodeAccountRepository leetCodeAccountRepository,
                          StudentGithubAuthRepository studentGithubAuthRepository,
                          StudentCollegeEmailAuthRepository studentCollegeEmailAuthRepository,
                          DepartmentCatalogService departmentCatalogService,
                          StudentRepository studentRepository,
                          ClassSectionService classSectionService) {
        this.authenticatedStudentService = authenticatedStudentService;
        this.leetCodeAccountRepository = leetCodeAccountRepository;
        this.studentGithubAuthRepository = studentGithubAuthRepository;
        this.studentCollegeEmailAuthRepository = studentCollegeEmailAuthRepository;
        this.departmentCatalogService = departmentCatalogService;
        this.studentRepository = studentRepository;
        this.classSectionService = classSectionService;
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
                departmentCatalogService.displayCodeFor(student.getDepartment()),
                student.getClassSection() != null ? student.getClassSection().getSection() : null,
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

    @Transactional
    public StudentProfileResponse updateMySection(String section) {
        Student student = authenticatedStudentService.getAuthenticatedStudent();

        String studentDepartment = student.getDepartment();
        if (studentDepartment == null || studentDepartment.trim().isEmpty()) {
            throw new BadRequestException("Student department must be configured before setting section");
        }

        Integer graduationYear = student.getGraduationYear();
        if (graduationYear == null) {
            throw new BadRequestException("Student graduation year must be configured before setting section");
        }

        String normalizedDepartment = departmentCatalogService.normalizeToCode(studentDepartment)
                .orElse(studentDepartment.toUpperCase(Locale.ROOT));

        String normalizedSection = section.trim().toUpperCase(Locale.ROOT);

        ClassSection classSection = classSectionService.getOrCreate(normalizedDepartment, normalizedSection, graduationYear);
        student.setClassSection(classSection);
        studentRepository.save(student);

        return getMyProfile();
    }
}
