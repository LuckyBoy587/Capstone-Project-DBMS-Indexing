package org.example.internshiptrainingplacement.service;

import org.example.internshiptrainingplacement.entity.Student;
import org.example.internshiptrainingplacement.exception.UnauthorizedException;
import org.example.internshiptrainingplacement.repository.StudentRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service
public class AuthenticatedStudentService {

    private final StudentRepository studentRepository;

    public AuthenticatedStudentService(StudentRepository studentRepository) {
        this.studentRepository = studentRepository;
    }

    public Student getAuthenticatedStudent() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new UnauthorizedException("Authentication required");
        }

        String email = String.valueOf(authentication.getPrincipal());
        return studentRepository.findByEmailIgnoreCaseAndIsActiveTrue(email)
                .orElseThrow(() -> new UnauthorizedException("Invalid authentication context"));
    }
}