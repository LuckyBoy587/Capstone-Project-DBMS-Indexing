package org.example.internshiptrainingplacement.service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import org.example.internshiptrainingplacement.dto.auth.GithubUserInfo;
import org.example.internshiptrainingplacement.dto.AuthLoginRequest;
import org.example.internshiptrainingplacement.dto.AuthLoginResponse;
import org.example.internshiptrainingplacement.dto.StudentBasicDto;
import org.example.internshiptrainingplacement.entity.Student;
import org.example.internshiptrainingplacement.exception.BadRequestException;
import org.example.internshiptrainingplacement.exception.UnauthorizedException;
import org.example.internshiptrainingplacement.repository.StudentRepository;
import org.example.internshiptrainingplacement.security.JwtService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
public class AuthService {

    private final StudentRepository studentRepository;
    private final JwtService jwtService;
    private final PasswordEncoder passwordEncoder;

    @Value("${spring.security.oauth2.client.registration.github.client-id:}")
    private String githubClientId;

    @Value("${spring.security.oauth2.client.registration.github.client-secret:}")
    private String githubClientSecret;

    public AuthService(StudentRepository studentRepository, JwtService jwtService, PasswordEncoder passwordEncoder) {
        this.studentRepository = studentRepository;
        this.jwtService = jwtService;
        this.passwordEncoder = passwordEncoder;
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

    public AuthLoginResponse loginWithGithub(String code) {
        if (isBlank(code)) {
            throw new BadRequestException("GitHub authorization code is required");
        }

        if (isBlank(githubClientId) || isBlank(githubClientSecret)) {
            throw new UnauthorizedException("GitHub OAuth is not configured on the server");
        }

        String accessToken = exchangeGithubCodeForToken(code);
        GithubUserInfo githubUser = fetchGithubUserProfile(accessToken);
        if (githubUser == null || isBlank(githubUser.getId())) {
            throw new UnauthorizedException("GitHub OAuth failed: unable to fetch user profile");
        }

        if (isBlank(githubUser.getEmail())) {
            githubUser.setEmail(fetchPrimaryGithubEmail(accessToken));
        }

        if (isBlank(githubUser.getEmail())) {
            throw new BadRequestException("No primary email found on GitHub account");
        }

        Student student = studentRepository.findByGithubId(githubUser.getId())
                .orElseGet(() -> studentRepository.findByEmail(githubUser.getEmail())
                        .map(existing -> {
                            existing.setGithubId(githubUser.getId());
                            existing.setAuthProvider("GITHUB");
                            return studentRepository.save(existing);
                        })
                        .orElseGet(() -> createStudentFromGithub(githubUser))
                );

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
                student.getCgpa(),
                student.getOnboardingStatus()
        );
    }

    private String exchangeGithubCodeForToken(String code) {
        RestTemplate rest = new RestTemplate();
        HttpHeaders headers = new HttpHeaders();
        headers.setAccept(List.of(MediaType.APPLICATION_JSON));
        headers.setContentType(MediaType.APPLICATION_JSON);

        Map<String, String> body = Map.of(
                "client_id", githubClientId,
                "client_secret", githubClientSecret,
                "code", code
        );

        ResponseEntity<Map> response = rest.postForEntity(
                "https://github.com/login/oauth/access_token",
                new HttpEntity<>(body, headers),
                Map.class
        );

        if (response.getBody() == null || !response.getBody().containsKey("access_token")) {
            throw new UnauthorizedException("GitHub OAuth failed: invalid or expired code");
        }
        return (String) response.getBody().get("access_token");
    }

    private GithubUserInfo fetchGithubUserProfile(String accessToken) {
        RestTemplate rest = new RestTemplate();
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(accessToken);

        ResponseEntity<GithubUserInfo> response = rest.exchange(
                "https://api.github.com/user",
                HttpMethod.GET,
                new HttpEntity<>(headers),
                GithubUserInfo.class
        );

        return response.getBody();
    }

    private String fetchPrimaryGithubEmail(String accessToken) {
        RestTemplate rest = new RestTemplate();
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(accessToken);

        ResponseEntity<List<Map<String, Object>>> response = rest.exchange(
                "https://api.github.com/user/emails",
                HttpMethod.GET,
                new HttpEntity<>(headers),
                new ParameterizedTypeReference<>() {
                }
        );

        return Objects.requireNonNull(response.getBody()).stream()
                .filter(e -> Boolean.TRUE.equals(e.get("primary")))
                .map(e -> (String) e.get("email"))
                .findFirst()
                .orElseThrow(() -> new BadRequestException("No primary email found on GitHub account"));
    }

    private Student createStudentFromGithub(GithubUserInfo githubUser) {
        Student student = new Student();
        student.setFullName(!isBlank(githubUser.getName()) ? githubUser.getName() : githubUser.getLogin());
        student.setEmail(githubUser.getEmail());
        student.setGithubId(githubUser.getId());
        student.setAuthProvider("GITHUB");
        student.setOnboardingStatus("GUEST");
        student.setPasswordHash(null);
        student.setIsActive(true);
        // College fields left as null initially for progressive onboarding
        student.setDepartment(null);
        student.setYearOfStudy(null);
        student.setGraduationYear(null);
        student.setCgpa(null);
        student.setCollegeRollNo(null);
        return studentRepository.save(student);
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}