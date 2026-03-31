package org.example.internshiptrainingplacement.service;

import java.time.LocalDateTime;
import org.example.internshiptrainingplacement.dto.MentorAssignmentRequest;
import org.example.internshiptrainingplacement.dto.MentorAssignmentResponse;
import org.example.internshiptrainingplacement.entity.FacultyMentor;
import org.example.internshiptrainingplacement.entity.PlacementCellUser;
import org.example.internshiptrainingplacement.entity.Student;
import org.example.internshiptrainingplacement.entity.StudentMentorAssignment;
import org.example.internshiptrainingplacement.exception.BadRequestException;
import org.example.internshiptrainingplacement.exception.ResourceNotFoundException;
import org.example.internshiptrainingplacement.repository.FacultyMentorRepository;
import org.example.internshiptrainingplacement.repository.PlacementCellUserRepository;
import org.example.internshiptrainingplacement.repository.StudentMentorAssignmentRepository;
import org.example.internshiptrainingplacement.repository.StudentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class MentorAssignmentService {

    private final StudentRepository studentRepository;
    private final FacultyMentorRepository facultyMentorRepository;
    private final PlacementCellUserRepository placementCellUserRepository;
    private final StudentMentorAssignmentRepository studentMentorAssignmentRepository;

    public MentorAssignmentService(StudentRepository studentRepository,
                                   FacultyMentorRepository facultyMentorRepository,
                                   PlacementCellUserRepository placementCellUserRepository,
                                   StudentMentorAssignmentRepository studentMentorAssignmentRepository) {
        this.studentRepository = studentRepository;
        this.facultyMentorRepository = facultyMentorRepository;
        this.placementCellUserRepository = placementCellUserRepository;
        this.studentMentorAssignmentRepository = studentMentorAssignmentRepository;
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

        PlacementCellUser assignedBy = placementCellUserRepository.findByEmailIgnoreCaseAndIsActiveTrue(assignedByEmail)
                .orElseThrow(() -> new ResourceNotFoundException("Placement cell user not found"));

        StudentMentorAssignment assignment = studentMentorAssignmentRepository
                .findByStudentStudentIdAndIsActiveTrue(studentId)
                .orElseGet(StudentMentorAssignment::new);

        assignment.setStudent(student);
        assignment.setMentor(mentor);
        assignment.setAssignedBy(assignedBy);
        assignment.setIsActive(true);

        StudentMentorAssignment saved = studentMentorAssignmentRepository.save(assignment);
        LocalDateTime assignedAt = saved.getAssignedAt() != null ? saved.getAssignedAt() : LocalDateTime.now();

        return new MentorAssignmentResponse(
                student.getStudentId(),
                mentor.getMentorId(),
                mentor.getFullName(),
                mentor.getDepartment(),
                assignedAt,
                saved.getIsActive()
        );
    }
}
