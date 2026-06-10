package org.example.internshiptrainingplacement.service;

import org.example.internshiptrainingplacement.dto.MentorProfileResponse;
import org.example.internshiptrainingplacement.dto.MentorProfileUpdateRequest;
import org.example.internshiptrainingplacement.entity.ClassSection;
import org.example.internshiptrainingplacement.entity.FacultyMentor;
import org.example.internshiptrainingplacement.exception.BadRequestException;
import org.example.internshiptrainingplacement.repository.FacultyMentorRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;
import java.util.Optional;

@Service
public class FacultyMentorService {

    private final AuthenticatedFacultyMentorService authenticatedFacultyMentorService;
    private final FacultyMentorRepository facultyMentorRepository;
    private final DepartmentCatalogService departmentCatalogService;
    private final ClassSectionService classSectionService;

    public FacultyMentorService(AuthenticatedFacultyMentorService authenticatedFacultyMentorService,
                                FacultyMentorRepository facultyMentorRepository,
                                DepartmentCatalogService departmentCatalogService,
                                ClassSectionService classSectionService) {
        this.authenticatedFacultyMentorService = authenticatedFacultyMentorService;
        this.facultyMentorRepository = facultyMentorRepository;
        this.departmentCatalogService = departmentCatalogService;
        this.classSectionService = classSectionService;
    }

    public MentorProfileResponse getMentorProfile() {
        FacultyMentor mentor = authenticatedFacultyMentorService.getAuthenticatedMentor();
        return toResponse(mentor);
    }

    @Transactional
    public MentorProfileResponse updateMentorProfile(MentorProfileUpdateRequest request) {
        FacultyMentor mentor = authenticatedFacultyMentorService.getAuthenticatedMentor();

        String department = request.department().trim();
        String normalizedDepartment = departmentCatalogService.normalizeToCode(department)
                .orElse(department.toUpperCase(Locale.ROOT));

        String section = request.section().trim().toUpperCase(Locale.ROOT);
        int graduationYear = request.graduationYear();

        ClassSection classSection = classSectionService.getOrCreate(normalizedDepartment, section, graduationYear);

        // Verify if this class section is already assigned to a different active mentor
        Optional<FacultyMentor> existingMentor = facultyMentorRepository.findByClassSection(classSection);
        if (existingMentor.isPresent() && !existingMentor.get().getMentorId().equals(mentor.getMentorId())) {
            throw new BadRequestException("This class section is already assigned to mentor: " + existingMentor.get().getFullName());
        }

        mentor.setClassSection(classSection);
        mentor.setDepartment(normalizedDepartment);
        facultyMentorRepository.save(mentor);

        return toResponse(mentor);
    }

    private MentorProfileResponse toResponse(FacultyMentor mentor) {
        return new MentorProfileResponse(
                mentor.getMentorId(),
                mentor.getFullName(),
                mentor.getEmail(),
                departmentCatalogService.displayCodeFor(mentor.getDepartment()),
                mentor.getClassSection() != null ? mentor.getClassSection().getSection() : null,
                mentor.getClassSection() != null ? mentor.getClassSection().getYear() : null
        );
    }
}
