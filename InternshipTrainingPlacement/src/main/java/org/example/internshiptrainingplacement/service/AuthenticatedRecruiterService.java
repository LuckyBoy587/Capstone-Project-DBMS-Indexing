package org.example.internshiptrainingplacement.service;

import org.example.internshiptrainingplacement.entity.Company;
import org.example.internshiptrainingplacement.exception.UnauthorizedException;
import org.example.internshiptrainingplacement.repository.CompanyRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service
public class AuthenticatedRecruiterService {

    private final CompanyRepository companyRepository;

    public AuthenticatedRecruiterService(CompanyRepository companyRepository) {
        this.companyRepository = companyRepository;
    }

    public String getAuthenticatedRecruiterEmail() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new UnauthorizedException("Authentication required");
        }
        return String.valueOf(authentication.getPrincipal());
    }

    public Company getRecruiterCompany() {
        String recruiterEmail = getAuthenticatedRecruiterEmail();
        return companyRepository.findByRecruiterEmailIgnoreCase(recruiterEmail)
                .orElseThrow(() -> new UnauthorizedException("Recruiter is not associated with any company"));
    }
}
