package org.example.internshiptrainingplacement.service;

import java.time.LocalDateTime;
import java.util.Locale;
import org.example.internshiptrainingplacement.dto.MentorAssignmentRequest;
import org.example.internshiptrainingplacement.dto.MentorAssignmentResponse;
import org.example.internshiptrainingplacement.entity.FacultyMentor;
import org.example.internshiptrainingplacement.entity.Student;
import org.example.internshiptrainingplacement.exception.BadRequestException;
import org.example.internshiptrainingplacement.exception.ResourceNotFoundException;
import org.example.internshiptrainingplacement.repository.FacultyMentorRepository;
import org.example.internshiptrainingplacement.repository.PlacementCellUserRepository;
import org.example.internshiptrainingplacement.repository.StudentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class MentorAssignmentService {

    private final StudentRepository studentRepository;
    private final FacultyMentorRepository facultyMentorRepository;
    private final PlacementCellUserRepository placementCellUserRepository;
    private final DepartmentCatalogService departmentCatalogService;
    private final ClassSectionService classSectionService;

    public MentorAssignmentService(StudentRepository studentRepository,
                                   FacultyMentorRepository facultyMentorRepository,
                                   PlacementCellUserRepository placementCellUserRepository,
                                   DepartmentCatalogService departmentCatalogService,
                                   ClassSectionService classSectionService) {
        this.studentRepository = studentRepository;
        this.facultyMentorRepository = facultyMentorRepository;
        this.placementCellUserRepository = placementCellUserRepository;
        this.departmentCatalogService = departmentCatalogService;
        this.classSectionService = classSectionService;
    }

    public MentorAssignmentResponse assignMentor(Long studentId, MentorAssignmentRequest request, String assignedByEmail) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found"));
        if (!Boolean.TRUE.equals(student.getIsActive())) {
            throw new BadRequestException("Cannot assign mentor to inactive student");
        }

        FacultyMentor mentor = facultyMentorRepository.findById(request.mentorId())
                .orElseThrow(() -> new ResourceNotFoundException("Mentor not found"));
        if (!Boolean.TRUE.equals(mentor.getIsActive())) {
            throw new BadRequestException("Cannot assign inactive mentor");
        }

        placementCellUserRepository.findByEmailIgnoreCaseAndIsActiveTrue(assignedByEmail)
                .orElseThrow(() -> new ResourceNotFoundException("Placement cell user not found"));

        String studentDepartment = trimToNull(student.getDepartment());
        if (studentDepartment == null) {
            throw new BadRequestException("Student department is not configured");
        }

        String normalizedDepartment = departmentCatalogService.normalizeToCode(studentDepartment)
                .orElse(studentDepartment.toUpperCase(Locale.ROOT));

        int year = student.getGraduationYear() != null ? student.getGraduationYear() : 2026;
        String section = (student.getClassSection() != null) ? student.getClassSection().getSection() : "A";
        org.example.internshiptrainingplacement.entity.ClassSection classSection =
                classSectionService.getOrCreate(normalizedDepartment, section, year);

        student.setClassSection(classSection);
        mentor.setClassSection(classSection);

        if (!normalizedDepartment.equalsIgnoreCase(studentDepartment)) {
            student.setDepartment(normalizedDepartment);
        }
        studentRepository.save(student);

        mentor.setDepartment(normalizedDepartment);
        FacultyMentor savedMentor = facultyMentorRepository.save(mentor);

        LocalDateTime assignedAt = LocalDateTime.now();

        return new MentorAssignmentResponse(
                student.getStudentId(),
                savedMentor.getMentorId(),
                savedMentor.getFullName(),
                normalizedDepartment,
                assignedAt,
                Boolean.TRUE
        );
    }

    private String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
