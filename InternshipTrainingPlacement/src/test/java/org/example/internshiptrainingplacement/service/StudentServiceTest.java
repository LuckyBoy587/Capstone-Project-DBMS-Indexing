package org.example.internshiptrainingplacement.service;

import org.example.internshiptrainingplacement.dto.StudentProfileResponse;
import org.example.internshiptrainingplacement.entity.ClassSection;
import org.example.internshiptrainingplacement.entity.Student;
import org.example.internshiptrainingplacement.exception.BadRequestException;
import org.example.internshiptrainingplacement.repository.LeetCodeAccountRepository;
import org.example.internshiptrainingplacement.repository.StudentCollegeEmailAuthRepository;
import org.example.internshiptrainingplacement.repository.StudentGithubAuthRepository;
import org.example.internshiptrainingplacement.repository.StudentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class StudentServiceTest {

    @Mock
    private AuthenticatedStudentService authenticatedStudentService;

    @Mock
    private LeetCodeAccountRepository leetCodeAccountRepository;

    @Mock
    private StudentGithubAuthRepository studentGithubAuthRepository;

    @Mock
    private StudentCollegeEmailAuthRepository studentCollegeEmailAuthRepository;

    @Mock
    private DepartmentCatalogService departmentCatalogService;

    @Mock
    private StudentRepository studentRepository;

    @Mock
    private ClassSectionService classSectionService;

    @InjectMocks
    private StudentService studentService;

    private Student student;

    @BeforeEach
    void setUp() {
        student = new Student();
        student.setStudentId(1L);
        student.setFullName("John Doe");
        student.setDepartment("IT");
        student.setGraduationYear(2027);
        student.setYearOfStudy(3);
        student.setIsActive(true);
    }

    @Test
    void updateMySection_whenSuccess_findsOrCreateClassSectionAndSavesStudent() {
        ClassSection classSection = new ClassSection("IT", "B", 2027);
        classSection.setId("IT-B-2027");

        when(authenticatedStudentService.getAuthenticatedStudent()).thenReturn(student);
        when(departmentCatalogService.normalizeToCode("IT")).thenReturn(Optional.of("IT"));
        when(classSectionService.getOrCreate("IT", "B", 2027)).thenReturn(classSection);
        when(leetCodeAccountRepository.findByStudentStudentId(1L)).thenReturn(Optional.empty());
        when(studentGithubAuthRepository.findById(1L)).thenReturn(Optional.empty());
        when(studentCollegeEmailAuthRepository.findById(1L)).thenReturn(Optional.empty());

        StudentProfileResponse response = studentService.updateMySection("B");

        assertThat(response).isNotNull();
        assertThat(student.getClassSection()).isEqualTo(classSection);
        verify(studentRepository, times(1)).save(student);
        verify(classSectionService, times(1)).getOrCreate("IT", "B", 2027);
    }

    @Test
    void updateMySection_whenDepartmentMissing_throwsBadRequestException() {
        student.setDepartment(null);
        when(authenticatedStudentService.getAuthenticatedStudent()).thenReturn(student);

        assertThatThrownBy(() -> studentService.updateMySection("B"))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("Student department must be configured before setting section");
    }

    @Test
    void updateMySection_whenGraduationYearMissing_throwsBadRequestException() {
        student.setGraduationYear(null);
        when(authenticatedStudentService.getAuthenticatedStudent()).thenReturn(student);

        assertThatThrownBy(() -> studentService.updateMySection("B"))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("Student graduation year must be configured before setting section");
    }
}
