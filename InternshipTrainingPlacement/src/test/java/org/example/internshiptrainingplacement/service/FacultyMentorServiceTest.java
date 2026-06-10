package org.example.internshiptrainingplacement.service;

import org.example.internshiptrainingplacement.dto.MentorProfileResponse;
import org.example.internshiptrainingplacement.dto.MentorProfileUpdateRequest;
import org.example.internshiptrainingplacement.entity.ClassSection;
import org.example.internshiptrainingplacement.entity.FacultyMentor;
import org.example.internshiptrainingplacement.exception.BadRequestException;
import org.example.internshiptrainingplacement.repository.FacultyMentorRepository;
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
class FacultyMentorServiceTest {

    @Mock
    private AuthenticatedFacultyMentorService authenticatedFacultyMentorService;

    @Mock
    private FacultyMentorRepository facultyMentorRepository;

    @Mock
    private DepartmentCatalogService departmentCatalogService;

    @Mock
    private ClassSectionService classSectionService;

    @InjectMocks
    private FacultyMentorService facultyMentorService;

    private FacultyMentor mentor;

    @BeforeEach
    void setUp() {
        mentor = new FacultyMentor();
        mentor.setMentorId(1L);
        mentor.setFullName("Dr. Smith");
        mentor.setEmail("smith@skcet.ac.in");
        mentor.setDepartment("IT");
    }

    @Test
    void getMentorProfile_returnsCorrectDetails() {
        ClassSection cs = new ClassSection("IT", "A", 2026);
        mentor.setClassSection(cs);

        when(authenticatedFacultyMentorService.getAuthenticatedMentor()).thenReturn(mentor);
        when(departmentCatalogService.displayCodeFor("IT")).thenReturn("IT");

        MentorProfileResponse response = facultyMentorService.getMentorProfile();

        assertThat(response).isNotNull();
        assertThat(response.fullName()).isEqualTo("Dr. Smith");
        assertThat(response.department()).isEqualTo("IT");
        assertThat(response.section()).isEqualTo("A");
        assertThat(response.graduationYear()).isEqualTo(2026);
    }

    @Test
    void updateMentorProfile_whenSuccess_updatesProfileAndSaves() {
        ClassSection cs = new ClassSection("IT", "B", 2027);
        cs.setId("IT-B-2027");
        MentorProfileUpdateRequest request = new MentorProfileUpdateRequest("IT", "B", 2027);

        when(authenticatedFacultyMentorService.getAuthenticatedMentor()).thenReturn(mentor);
        when(departmentCatalogService.normalizeToCode("IT")).thenReturn(Optional.of("IT"));
        when(classSectionService.getOrCreate("IT", "B", 2027)).thenReturn(cs);
        when(facultyMentorRepository.findByClassSection(cs)).thenReturn(Optional.empty());

        MentorProfileResponse response = facultyMentorService.updateMentorProfile(request);

        assertThat(response).isNotNull();
        assertThat(mentor.getDepartment()).isEqualTo("IT");
        assertThat(mentor.getClassSection()).isEqualTo(cs);
        verify(facultyMentorRepository, times(1)).save(mentor);
    }

    @Test
    void updateMentorProfile_whenSectionAlreadyAssignedToOtherMentor_throwsBadRequestException() {
        ClassSection cs = new ClassSection("IT", "B", 2027);
        cs.setId("IT-B-2027");
        MentorProfileUpdateRequest request = new MentorProfileUpdateRequest("IT", "B", 2027);

        FacultyMentor otherMentor = new FacultyMentor();
        otherMentor.setMentorId(2L);
        otherMentor.setFullName("Dr. Jones");

        when(authenticatedFacultyMentorService.getAuthenticatedMentor()).thenReturn(mentor);
        when(departmentCatalogService.normalizeToCode("IT")).thenReturn(Optional.of("IT"));
        when(classSectionService.getOrCreate("IT", "B", 2027)).thenReturn(cs);
        when(facultyMentorRepository.findByClassSection(cs)).thenReturn(Optional.of(otherMentor));

        assertThatThrownBy(() -> facultyMentorService.updateMentorProfile(request))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("This class section is already assigned to mentor");
    }
}
