package org.example.internshiptrainingplacement.service;

import org.example.internshiptrainingplacement.entity.FacultyMentor;
import org.example.internshiptrainingplacement.exception.UnauthorizedException;
import org.example.internshiptrainingplacement.repository.FacultyMentorRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service
public class AuthenticatedFacultyMentorService {

    private final FacultyMentorRepository facultyMentorRepository;

    public AuthenticatedFacultyMentorService(FacultyMentorRepository facultyMentorRepository) {
        this.facultyMentorRepository = facultyMentorRepository;
    }

    public FacultyMentor getAuthenticatedMentor() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new UnauthorizedException("Authentication required");
        }

        String email = String.valueOf(authentication.getPrincipal());
        return facultyMentorRepository.findByEmailIgnoreCaseAndIsActiveTrue(email)
                .orElseThrow(() -> new UnauthorizedException("Invalid mentor authentication context"));
    }
}
