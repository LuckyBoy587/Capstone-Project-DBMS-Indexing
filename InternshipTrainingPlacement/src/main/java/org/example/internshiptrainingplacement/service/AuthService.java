package org.example.internshiptrainingplacement.service;

import org.example.internshiptrainingplacement.dto.AuthLoginRequest;
import org.example.internshiptrainingplacement.dto.AuthLoginResponse;
import org.example.internshiptrainingplacement.dto.StudentBasicDto;
import org.example.internshiptrainingplacement.entity.Student;
import org.example.internshiptrainingplacement.exception.BadRequestException;
import org.example.internshiptrainingplacement.exception.UnauthorizedException;
import org.example.internshiptrainingplacement.repository.StudentRepository;
import org.example.internshiptrainingplacement.security.JwtService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final StudentRepository studentRepository;
    private final JwtService jwtService;
    // private final PasswordEncoder passwordEncoder;

    public AuthService(StudentRepository studentRepository, JwtService jwtService, PasswordEncoder passwordEncoder) {
        this.studentRepository = studentRepository;
        this.jwtService = jwtService;
        // this.passwordEncoder = passwordEncoder;
    }

    public AuthLoginResponse login(AuthLoginRequest request) {
        if (request == null || isBlank(request.email()) || isBlank(request.password())) {
            throw new BadRequestException("email and password are required");
        }

        Student student = studentRepository.findByEmailIgnoreCaseAndIsActiveTrue(request.email())
                .orElseThrow(() -> new UnauthorizedException("Student with email " + request.email() + " not found or inactive"));

        if (!passwordMatches(request.password(), student.getPasswordHash())) {
            throw new UnauthorizedException("Incorrect password");
        }

        String token = jwtService.generateToken(student.getEmail());
        return new AuthLoginResponse(token, toStudentBasicDto(student));
    }

    private boolean passwordMatches(String rawPassword, String storedHash) {
        if (isBlank(rawPassword) || isBlank(storedHash)) {
            return false;
        }

//        if (storedHash.startsWith("$2a$") || storedHash.startsWith("$2b$") || storedHash.startsWith("$2y$")) {
//            try {
//                return passwordEncoder.matches(rawPassword, storedHash);
//            } catch (IllegalArgumentException ex) {
//                return rawPassword.equals(storedHash);
//            }
//        }

        return rawPassword.equals(storedHash);
    }

    private StudentBasicDto toStudentBasicDto(Student student) {
        return new StudentBasicDto(
                student.getStudentId(),
                student.getFullName(),
                student.getEmail(),
                student.getDepartment(),
                student.getYearOfStudy(),
                student.getGraduationYear(),
                student.getCgpa()
        );
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}