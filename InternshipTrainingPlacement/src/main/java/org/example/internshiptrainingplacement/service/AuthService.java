package org.example.internshiptrainingplacement.service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import org.example.internshiptrainingplacement.dto.AuthLoginRequest;
import org.example.internshiptrainingplacement.dto.AuthLoginResponse;
import org.example.internshiptrainingplacement.dto.StudentBasicDto;
import org.example.internshiptrainingplacement.dto.auth.GithubUserInfo;
import org.example.internshiptrainingplacement.entity.Student;
import org.example.internshiptrainingplacement.entity.StudentGithubAuth;
import org.example.internshiptrainingplacement.entity.StudentLocalAuth;
import org.example.internshiptrainingplacement.exception.BadRequestException;
import org.example.internshiptrainingplacement.exception.UnauthorizedException;
import org.example.internshiptrainingplacement.repository.StudentGithubAuthRepository;
import org.example.internshiptrainingplacement.repository.StudentLocalAuthRepository;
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
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

@Service
public class AuthService {

    private final StudentRepository studentRepository;
    private final StudentLocalAuthRepository studentLocalAuthRepository;
    private final StudentGithubAuthRepository studentGithubAuthRepository;
    private final JwtService jwtService;
    // private final PasswordEncoder passwordEncoder;

    @Value("${spring.security.oauth2.client.registration.github.client-id:}")
    private String githubClientId;

    @Value("${spring.security.oauth2.client.registration.github.client-secret:}")
    private String githubClientSecret;

    public AuthService(StudentRepository studentRepository,
                       StudentLocalAuthRepository studentLocalAuthRepository,
                       StudentGithubAuthRepository studentGithubAuthRepository,
                       JwtService jwtService,
                       PasswordEncoder passwordEncoder) {
        this.studentRepository = studentRepository;
        this.studentLocalAuthRepository = studentLocalAuthRepository;
        this.studentGithubAuthRepository = studentGithubAuthRepository;
        this.jwtService = jwtService;
        // this.passwordEncoder = passwordEncoder;
    }

    public AuthLoginResponse login(AuthLoginRequest request) {
        if (request == null || isBlank(request.email()) || isBlank(request.password())) {
            throw new BadRequestException("email and password are required");
        }

        // Search only in local auth (college mail)
        StudentLocalAuth localAuth = studentLocalAuthRepository.findByEmail(request.email())
                .orElseThrow(() -> new UnauthorizedException("Student with college email " + request.email() + " not found"));

        Student student = localAuth.getStudent();
        if (student == null || !Boolean.TRUE.equals(student.getIsActive())) {
            throw new UnauthorizedException("Student account is inactive");
        }

        if (!passwordMatches(request.password(), localAuth.getPasswordHash())) {
            throw new UnauthorizedException("Incorrect password");
        }

        String token = jwtService.generateToken(localAuth.getEmail());
        return new AuthLoginResponse(token, toStudentBasicDto(student));
    }

    @Transactional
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

        final String githubEmail = githubUser.getEmail();
        StudentGithubAuth githubAuthEntity = studentGithubAuthRepository.findByGithubId(githubUser.getId())
                .map(githubAuth -> {
                    // Update username or personal email if they changed
                    boolean changed = false;
                    if (!Objects.equals(githubAuth.getGithubUsername(), githubUser.getLogin())) {
                        githubAuth.setGithubUsername(githubUser.getLogin());
                        changed = true;
                    }
                    if (!Objects.equals(githubAuth.getEmail(), githubUser.getEmail())) {
                        githubAuth.setEmail(githubUser.getEmail());
                        changed = true;
                    }
                    if (changed) {
                        studentGithubAuthRepository.save(githubAuth);
                    }
                    return githubAuth;
                })
                .orElseGet(() -> {
                    // Search by primary email or look for an existing GitHub auth with this personal email?
                    // Usually we search by the primary email to link to an existing profile.
                    return studentRepository.findByEmail(githubEmail)
                            .map(existing -> {
                                StudentGithubAuth newGithubAuth = new StudentGithubAuth();
                                newGithubAuth.setStudent(existing);
                                newGithubAuth.setGithubId(githubUser.getId());
                                newGithubAuth.setGithubUsername(githubUser.getLogin());
                                newGithubAuth.setEmail(githubEmail);
                                return studentGithubAuthRepository.save(newGithubAuth);
                            })
                            .orElseGet(() -> {
                                Student newStudent = createStudentWithGithub(githubUser);
                                return studentGithubAuthRepository.findById(newStudent.getStudentId()).orElseThrow();
                            });
                });

        Student student = githubAuthEntity.getStudent();
        String token = jwtService.generateToken(githubAuthEntity.getEmail());
        return new AuthLoginResponse(token, toStudentBasicDto(student));
    }

    private boolean passwordMatches(String rawPassword, String storedHash) {
        if (isBlank(rawPassword) || isBlank(storedHash)) {
            return false;
        }
        return rawPassword.equals(storedHash);
    }

    private StudentBasicDto toStudentBasicDto(Student student) {
        StudentGithubAuth githubAuth = studentGithubAuthRepository.findById(student.getStudentId()).orElse(null);
        StudentLocalAuth localAuth = studentLocalAuthRepository.findById(student.getStudentId()).orElse(null);
        
        String githubUsername = githubAuth != null ? githubAuth.getGithubUsername() : null;
        String collegeEmail = localAuth != null ? localAuth.getEmail() : null;
        String personalEmail = githubAuth != null ? githubAuth.getEmail() : null;

        return new StudentBasicDto(
                student.getStudentId(),
                student.getFullName(),
                collegeEmail,
                personalEmail,
                student.getDepartment(),
                student.getYearOfStudy(),
                student.getGraduationYear(),
                student.getCgpa(),
                student.getOnboardingStatus(),
                githubUsername,
                githubUsername != null ? "https://github.com/" + githubUsername : null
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
                "code", code,
                "redirect_uri", "http://localhost:5173/auth/callback"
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

    private Student createStudentWithGithub(GithubUserInfo githubUser) {
        Student student = new Student();
        student.setFullName(!isBlank(githubUser.getName()) ? githubUser.getName() : githubUser.getLogin());
        student.setOnboardingStatus("GUEST");
        student.setIsActive(true);
        // College fields left as null initially for progressive onboarding
        student.setDepartment(null);
        student.setYearOfStudy(null);
        student.setGraduationYear(null);
        student.setCgpa(null);
        student.setCollegeRollNo(null);
        student = studentRepository.save(student);

        StudentGithubAuth githubAuth = new StudentGithubAuth();
        githubAuth.setStudent(student);
        githubAuth.setGithubId(githubUser.getId());
        githubAuth.setGithubUsername(githubUser.getLogin());
        githubAuth.setEmail(githubUser.getEmail());
        studentGithubAuthRepository.save(githubAuth);

        return student;
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}