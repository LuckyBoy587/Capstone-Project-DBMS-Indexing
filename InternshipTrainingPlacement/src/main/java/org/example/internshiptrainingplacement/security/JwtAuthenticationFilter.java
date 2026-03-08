package org.example.internshiptrainingplacement.security;

import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import org.example.internshiptrainingplacement.entity.FacultyMentor;
import org.example.internshiptrainingplacement.entity.PlacementCellUser;
import org.example.internshiptrainingplacement.entity.Student;
import org.example.internshiptrainingplacement.repository.CompanyRepository;
import org.example.internshiptrainingplacement.repository.FacultyMentorRepository;
import org.example.internshiptrainingplacement.repository.PlacementCellUserRepository;
import org.example.internshiptrainingplacement.repository.StudentRepository;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final StudentRepository studentRepository;
    private final CompanyRepository companyRepository;
    private final FacultyMentorRepository facultyMentorRepository;
    private final PlacementCellUserRepository placementCellUserRepository;

    public JwtAuthenticationFilter(JwtService jwtService,
                                   StudentRepository studentRepository,
                                   CompanyRepository companyRepository,
                                   FacultyMentorRepository facultyMentorRepository,
                                   PlacementCellUserRepository placementCellUserRepository) {
        this.jwtService = jwtService;
        this.studentRepository = studentRepository;
        this.companyRepository = companyRepository;
        this.facultyMentorRepository = facultyMentorRepository;
        this.placementCellUserRepository = placementCellUserRepository;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {

        String authHeader = request.getHeader(HttpHeaders.AUTHORIZATION);
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        if (SecurityContextHolder.getContext().getAuthentication() != null) {
            filterChain.doFilter(request, response);
            return;
        }

        String token = authHeader.substring(7);
        try {
            String email = jwtService.extractSubject(token);
            List<String> tokenRoles = jwtService.extractRoles(token);
            Student student = studentRepository.findByAnyEmailAndIsActiveTrue(email).orElse(null);
            FacultyMentor facultyMentor = facultyMentorRepository.findByEmailIgnoreCaseAndIsActiveTrue(email).orElse(null);
            PlacementCellUser placementCellUser = placementCellUserRepository.findByEmailIgnoreCaseAndIsActiveTrue(email).orElse(null);
            Student student = studentRepository.findByAnyEmailAndIsActiveTrue(email).orElse(null);

            boolean recruiterExists = false;
            try {
                recruiterExists = companyRepository.existsByRecruiterEmailIgnoreCase(email);
            } catch (Exception ex) {
                // Gracefully handle missing company table or DB errors
            }

            if ((student != null || recruiterExists || facultyMentor != null || placementCellUser != null)
                    && jwtService.isTokenValid(token, email)) {
                List<SimpleGrantedAuthority> roles = new ArrayList<>();
                if (student != null) {
                    roles.add(new SimpleGrantedAuthority("ROLE_STUDENT"));
                }
                if (recruiterExists) {
                    roles.add(new SimpleGrantedAuthority("ROLE_RECRUITER"));
                }
                if (facultyMentor != null && tokenRoles.contains("FACULTY_MENTOR")) {
                    roles.add(new SimpleGrantedAuthority("ROLE_FACULTY_MENTOR"));
                }
                if (placementCellUser != null && tokenRoles.contains("PLACEMENT_CELL")) {
                    roles.add(new SimpleGrantedAuthority("ROLE_PLACEMENT_CELL"));
                }

                UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
                        email,
                        null,
                        roles
                );
                authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                SecurityContextHolder.getContext().setAuthentication(authentication);
            }
        } catch (JwtException | IllegalArgumentException ignored) {
            // Leave unauthenticated when token parsing/validation fails.
        } catch (Exception ex) {
            // Handle unexpected errors (e.g., DB issues) without breaking the filter chain
        }

        filterChain.doFilter(request, response);
    }
}
