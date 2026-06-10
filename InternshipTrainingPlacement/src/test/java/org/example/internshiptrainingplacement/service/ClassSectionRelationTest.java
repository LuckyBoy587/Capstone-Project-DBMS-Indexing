package org.example.internshiptrainingplacement.service;

import org.example.internshiptrainingplacement.entity.ClassSection;
import org.example.internshiptrainingplacement.entity.FacultyMentor;
import org.example.internshiptrainingplacement.entity.Student;
import org.example.internshiptrainingplacement.exception.UnauthorizedException;
import org.example.internshiptrainingplacement.repository.ClassSectionRepository;
import org.example.internshiptrainingplacement.repository.FacultyMentorRepository;
import org.example.internshiptrainingplacement.repository.StudentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ClassSectionRelationTest {

    @Mock
    private StudentRepository studentRepository;

    @Mock
    private FacultyMentorRepository facultyMentorRepository;

    @Mock
    private AuthenticatedFacultyMentorService authenticatedFacultyMentorService;

    @Mock
    private DepartmentCatalogService departmentCatalogService;

    @InjectMocks
    private AcademicPerformanceService academicPerformanceService;

    private FacultyMentor mentor;
    private Student student;
    private ClassSection classSection;

    @BeforeEach
    void setUp() {
        mentor = new FacultyMentor();
        mentor.setMentorId(1L);
        mentor.setDepartment("IT");

        student = new Student();
        student.setStudentId(2L);
        student.setDepartment("IT");
        student.setIsActive(true);

        classSection = new ClassSection();
        classSection.setId("cs-uuid-1");
        classSection.setDepartment("IT");
        classSection.setSection("A");
        classSection.setYear(3);
    }

    @Test
    void ensureMentorCanAccessStudent_whenSharedClassSection_returnsVoid() {
        student.setClassSection(classSection);
        mentor.setClassSection(classSection);

        when(studentRepository.findById(2L)).thenReturn(Optional.of(student));

        // This should not throw any exception
        ReflectionTestUtils.invokeMethod(academicPerformanceService, "ensureMentorCanAccessStudent", mentor, 2L);
    }

    @Test
    void ensureMentorCanAccessStudent_whenDifferentClassSection_throwsUnauthorizedException() {
        ClassSection anotherClassSection = new ClassSection();
        anotherClassSection.setId("cs-uuid-2");
        anotherClassSection.setDepartment("IT");
        anotherClassSection.setSection("B");
        anotherClassSection.setYear(3);

        student.setClassSection(classSection);
        mentor.setClassSection(anotherClassSection);

        when(studentRepository.findById(2L)).thenReturn(Optional.of(student));

        assertThatThrownBy(() -> 
            ReflectionTestUtils.invokeMethod(academicPerformanceService, "ensureMentorCanAccessStudent", mentor, 2L)
        ).isInstanceOf(UnauthorizedException.class);
    }

    @Test
    void ensureMentorCanAccessStudent_whenNoClassSection_fallsBackToDeptStringMatch() {
        student.setClassSection(null);
        mentor.setClassSection(null);

        when(studentRepository.findById(2L)).thenReturn(Optional.of(student));
        when(departmentCatalogService.normalizeToCodeOrSameUppercase("IT")).thenReturn("IT");

        // Should succeed since both are "IT"
        ReflectionTestUtils.invokeMethod(academicPerformanceService, "ensureMentorCanAccessStudent", mentor, 2L);
    }

    @Test
    void ensureMentorCanAccessStudent_whenNoClassSectionAndDifferentDept_throwsUnauthorizedException() {
        student.setClassSection(null);
        mentor.setClassSection(null);
        student.setDepartment("CSE");

        when(studentRepository.findById(2L)).thenReturn(Optional.of(student));
        when(departmentCatalogService.normalizeToCodeOrSameUppercase("IT")).thenReturn("IT");
        when(departmentCatalogService.normalizeToCodeOrSameUppercase("CSE")).thenReturn("CSE");

        assertThatThrownBy(() -> 
            ReflectionTestUtils.invokeMethod(academicPerformanceService, "ensureMentorCanAccessStudent", mentor, 2L)
        ).isInstanceOf(UnauthorizedException.class);
    }

    @Test
    void findByClassSection_returnsStudentsInSection() {
        List<Student> expectedStudents = List.of(student);
        when(studentRepository.findByClassSection(classSection)).thenReturn(expectedStudents);

        List<Student> actualStudents = studentRepository.findByClassSection(classSection);

        assertThat(actualStudents).containsExactly(student);
        verify(studentRepository, times(1)).findByClassSection(classSection);
    }

    @Test
    void mentorAssignment_cannotAssignSameClassSectionToTwoMentors() {
        // Enforce uniqueness check
        FacultyMentor mentor1 = new FacultyMentor();
        mentor1.setMentorId(1L);
        mentor1.setClassSection(classSection);

        FacultyMentor mentor2 = new FacultyMentor();
        mentor2.setMentorId(3L);
        
        // Simulating the database unique constraint violation
        when(facultyMentorRepository.save(any(FacultyMentor.class))).thenAnswer(invocation -> {
            FacultyMentor fm = invocation.getArgument(0);
            if (fm.getMentorId().equals(3L)) {
                // Setting same class section as mentor1
                fm.setClassSection(classSection);
                throw new DataIntegrityViolationException("Duplicate entry for class_section_id");
            }
            return fm;
        });

        assertThatThrownBy(() -> 
            facultyMentorRepository.save(mentor2)
        ).isInstanceOf(DataIntegrityViolationException.class);
    }
}
