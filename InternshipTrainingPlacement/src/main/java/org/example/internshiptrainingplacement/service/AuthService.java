package org.example.internshiptrainingplacement.service;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import org.example.internshiptrainingplacement.dto.AuthLoginResponse;
import org.example.internshiptrainingplacement.dto.StudentBasicDto;
import org.example.internshiptrainingplacement.dto.auth.EmailPasswordLoginRequest;
import org.example.internshiptrainingplacement.dto.auth.GithubUserInfo;
import org.example.internshiptrainingplacement.dto.auth.RoleLoginResponse;
import org.example.internshiptrainingplacement.entity.FacultyMentor;
import org.example.internshiptrainingplacement.entity.PlacementCellUser;
import org.example.internshiptrainingplacement.entity.Student;
import org.example.internshiptrainingplacement.entity.StudentCollegeEmailAuth;
import org.example.internshiptrainingplacement.entity.StudentGithubAuth;
import org.example.internshiptrainingplacement.exception.BadRequestException;
import org.example.internshiptrainingplacement.exception.UnauthorizedException;
import org.example.internshiptrainingplacement.repository.FacultyMentorRepository;
import org.example.internshiptrainingplacement.repository.PlacementCellUserRepository;
import org.example.internshiptrainingplacement.repository.StudentCollegeEmailAuthRepository;
import org.example.internshiptrainingplacement.repository.StudentGithubAuthRepository;
import org.example.internshiptrainingplacement.dto.StudentRegisterRequest;
import org.example.internshiptrainingplacement.dto.GoogleTokenVerifyResponse;

import com.google.api.client.googleapis.auth.oauth2.GoogleIdToken;
import com.google.api.client.googleapis.auth.oauth2.GoogleIdTokenVerifier;
import com.google.api.client.http.javanet.NetHttpTransport;
import com.google.api.client.json.gson.GsonFactory;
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
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Service
public class AuthService {

    private static final Logger logger = LoggerFactory.getLogger(AuthService.class);

    private final StudentRepository studentRepository;
    private final StudentGithubAuthRepository studentGithubAuthRepository;
    private final StudentCollegeEmailAuthRepository studentCollegeEmailAuthRepository;
    private final FacultyMentorRepository facultyMentorRepository;
    private final PlacementCellUserRepository placementCellUserRepository;
    private final DepartmentCatalogService departmentCatalogService;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    @Value("${spring.security.oauth2.client.registration.github.client-id:}")
    private String githubClientId;

    @Value("${spring.security.oauth2.client.registration.github.client-secret:}")
    private String githubClientSecret;

    @Value("${app.google.client-id:}")
    private String googleClientId;

    public AuthService(StudentRepository studentRepository,
                       StudentGithubAuthRepository studentGithubAuthRepository,
                       StudentCollegeEmailAuthRepository studentCollegeEmailAuthRepository,
                       FacultyMentorRepository facultyMentorRepository,
                       PlacementCellUserRepository placementCellUserRepository,
                       DepartmentCatalogService departmentCatalogService,
                       PasswordEncoder passwordEncoder,
                       JwtService jwtService) {
        this.studentRepository = studentRepository;
        this.studentGithubAuthRepository = studentGithubAuthRepository;
        this.studentCollegeEmailAuthRepository = studentCollegeEmailAuthRepository;
        this.facultyMentorRepository = facultyMentorRepository;
        this.placementCellUserRepository = placementCellUserRepository;
        this.departmentCatalogService = departmentCatalogService;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @Transactional
    public AuthLoginResponse loginWithGithub(String code) {
        logger.debug("Starting GitHub login process with code");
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
                    return studentRepository.findByGithubEmail(githubEmail)
                            .map(existing -> {
                                StudentGithubAuth newGithubAuth = new StudentGithubAuth();
                                newGithubAuth.setStudent(existing);
                                newGithubAuth.setGithubId(githubUser.getId());
                                newGithubAuth.setGithubUsername(githubUser.getLogin());
                                newGithubAuth.setEmail(githubEmail);
                                return studentGithubAuthRepository.save(newGithubAuth);
                            })
                            .orElseThrow(() -> new UnauthorizedException("User not registered. Please create an account."));
                });

        Student student = githubAuthEntity.getStudent();

        // Generate JWT with college email (primary identifier) if available, else GitHub email
        String jwtEmail = studentCollegeEmailAuthRepository.findById(student.getStudentId())
                .map(StudentCollegeEmailAuth::getCollegeEmail)
                .orElse(githubAuthEntity.getEmail());

        String token = jwtService.generateToken(jwtEmail);
        return new AuthLoginResponse(token, toStudentBasicDto(student));
    }

    @Transactional
    public AuthLoginResponse registerStudent(StudentRegisterRequest request) {
        logger.debug("Starting student registration process");
        if (isBlank(request.getGithubCode())) {
            throw new BadRequestException("GitHub authorization code is required");
        }
        if (isBlank(request.getGoogleToken())) {
            throw new BadRequestException("Google token is required");
        }
        if (isBlank(googleClientId)) {
            throw new UnauthorizedException("Google OAuth is not configured on the server");
        }

        // 1. Exchange Github Code
        String accessToken = exchangeGithubCodeForToken(request.getGithubCode());
        GithubUserInfo githubUser = fetchGithubUserProfile(accessToken);
        if (githubUser == null || isBlank(githubUser.getId())) {
            throw new UnauthorizedException("GitHub OAuth failed: unable to fetch user profile");
        }
        if (isBlank(githubUser.getEmail())) {
            githubUser.setEmail(fetchPrimaryGithubEmail(accessToken));
        }

        // 2. Verify Google Token
        GoogleTokenVerifyResponse googleVerifyInfo = verifyGoogleToken(request.getGoogleToken());
        String collegeEmail = googleVerifyInfo.getEmail();
        String googleSub = googleVerifyInfo.getSub();

        // 3. Check if student already exists by college email
        if (studentCollegeEmailAuthRepository.findByCollegeEmail(collegeEmail).isPresent()) {
            throw new BadRequestException("Student with this college email already exists");
        }
        // Check if student exists by google sub
        if (googleSub != null && studentCollegeEmailAuthRepository.findByGoogleSub(googleSub).isPresent()) {
            throw new BadRequestException("This Google account is already registered");
        }
        // Check if student exists by github id
        if (studentGithubAuthRepository.findByGithubId(githubUser.getId()).isPresent()) {
            throw new BadRequestException("This GitHub account is already registered");
        }

        // 4. Create Student
        Student student = new Student();
        student.setFullName(!isBlank(request.getFullName()) ? request.getFullName() : githubUser.getName());
        student.setPhone(request.getPhone());
        student.setCollegeRollNo(request.getCollegeRollNo());
        String normalizedDepartment = departmentCatalogService.normalizeToCode(request.getDepartment())
            .orElseThrow(() -> new BadRequestException("Invalid department. Select a valid department from the catalog."));
        student.setDepartment(normalizedDepartment);
        student.setYearOfStudy(request.getYearOfStudy());
        student.setGraduationYear(request.getGraduationYear());
        student.setCgpa(request.getCgpa());
        student.setOnboardingStatus("ACTIVE");
        student.setIsActive(true);
        student = studentRepository.save(student);

        // 5. Create GitHub Auth
        StudentGithubAuth githubAuth = new StudentGithubAuth();
        githubAuth.setStudent(student);
        githubAuth.setGithubId(githubUser.getId());
        githubAuth.setGithubUsername(githubUser.getLogin());
        githubAuth.setEmail(githubUser.getEmail());
        studentGithubAuthRepository.save(githubAuth);

        // 6. Create College Email Auth
        StudentCollegeEmailAuth collegeEmailAuth = new StudentCollegeEmailAuth();
        collegeEmailAuth.setStudent(student);
        collegeEmailAuth.setCollegeEmail(collegeEmail);
        collegeEmailAuth.setGoogleSub(googleSub);
        studentCollegeEmailAuthRepository.save(collegeEmailAuth);

        String token = jwtService.generateToken(collegeEmail);
        return new AuthLoginResponse(token, toStudentBasicDto(student));
    }

    private StudentBasicDto toStudentBasicDto(Student student) {
        StudentGithubAuth githubAuth = studentGithubAuthRepository.findById(student.getStudentId()).orElse(null);
        StudentCollegeEmailAuth collegeEmailAuth = studentCollegeEmailAuthRepository.findById(student.getStudentId()).orElse(null);

        String githubUsername = githubAuth != null ? githubAuth.getGithubUsername() : null;
        String personalEmail = githubAuth != null ? githubAuth.getEmail() : null;
        String collegeEmail = collegeEmailAuth != null ? collegeEmailAuth.getCollegeEmail() : null;

        return new StudentBasicDto(
                student.getStudentId(),
                student.getFullName(),
                collegeEmail,
                personalEmail,
                departmentCatalogService.displayCodeFor(student.getDepartment()),
                student.getYearOfStudy(),
                student.getGraduationYear(),
                student.getCgpa(),
                student.getOnboardingStatus(),
                githubUsername,
                githubUsername != null ? "https://github.com/" + githubUsername : null
        );
    }

    private String exchangeGithubCodeForToken(String code) {
        logger.debug("Exchanging GitHub code for access token");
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

    public GoogleTokenVerifyResponse verifyGoogleToken(String idTokenString) {
        logger.debug("Verifying Google ID token");
        if (isBlank(googleClientId)) {
            throw new UnauthorizedException("Google OAuth is not configured on the server");
        }
        try {
            GoogleIdTokenVerifier verifier = new GoogleIdTokenVerifier.Builder(
                    new NetHttpTransport(), new GsonFactory())
                    .setAudience(Collections.singletonList(googleClientId))
                    .build();

            GoogleIdToken idToken = verifier.verify(idTokenString);
            if (idToken != null) {
                GoogleIdToken.Payload payload = idToken.getPayload();
                String collegeEmail = payload.getEmail();
                Boolean emailVerified = payload.getEmailVerified();
                String sub = payload.getSubject();

                if (!Boolean.TRUE.equals(emailVerified)) {
                    throw new UnauthorizedException("Google email is not verified");
                }
                if (collegeEmail == null || !collegeEmail.endsWith("@skcet.ac.in")) {
                    throw new UnauthorizedException("Only @skcet.ac.in emails are allowed");
                }

                String name = (String) payload.get("name");

                // Extract roll number (e.g., from 727721eucs123@skcet.ac.in -> 727721eucs123)
                String rollNo = collegeEmail.substring(0, collegeEmail.indexOf('@')).toUpperCase();

                return new GoogleTokenVerifyResponse(collegeEmail, name, rollNo, sub);

            } else {
                throw new UnauthorizedException("Invalid Google token");
            }
        } catch (Exception e) {
            throw new UnauthorizedException("Google token verification failed: " + e.getMessage());
        }
    }

    @Transactional
    public AuthLoginResponse loginWithCollegeEmail(String googleToken) {
        logger.debug("Starting college email login process");
        if (isBlank(googleToken)) {
            throw new BadRequestException("Google token is required");
        }

        GoogleTokenVerifyResponse googleVerifyInfo = verifyGoogleToken(googleToken);
        String collegeEmail = googleVerifyInfo.getEmail();
        String googleSub = googleVerifyInfo.getSub();

        // Look up by google_sub first (most reliable), then fall back to college_email
        StudentCollegeEmailAuth collegeEmailAuth = studentCollegeEmailAuthRepository.findByGoogleSub(googleSub)
                .or(() -> studentCollegeEmailAuthRepository.findByCollegeEmail(collegeEmail))
                .orElseThrow(() -> new UnauthorizedException("User not registered. Please create an account."));

        Student student = collegeEmailAuth.getStudent();
        if (!Boolean.TRUE.equals(student.getIsActive())) {
            throw new UnauthorizedException("Account is deactivated");
        }

        String token = jwtService.generateToken(collegeEmailAuth.getCollegeEmail());
        return new AuthLoginResponse(token, toStudentBasicDto(student));
    }

    @Transactional(readOnly = true)
    public RoleLoginResponse loginFacultyMentor(EmailPasswordLoginRequest request) {
        if (request == null || isBlank(request.email()) || isBlank(request.password())) {
            throw new BadRequestException("Email and password are required");
        }

        FacultyMentor mentor = facultyMentorRepository.findByEmailIgnoreCaseAndIsActiveTrue(request.email())
                .orElseThrow(() -> new UnauthorizedException("Invalid email or password"));

        if (!passwordEncoder.matches(request.password(), mentor.getPasswordHash())) {
            throw new UnauthorizedException("Invalid email or password");
        }

        String token = jwtService.generateToken(mentor.getEmail(), List.of("FACULTY_MENTOR"));
        return new RoleLoginResponse(token, "FACULTY_MENTOR", mentor.getEmail(), mentor.getFullName());
    }

    @Transactional(readOnly = true)
    public RoleLoginResponse loginPlacementCell(EmailPasswordLoginRequest request) {
        if (request == null || isBlank(request.email()) || isBlank(request.password())) {
            throw new BadRequestException("Email and password are required");
        }

        PlacementCellUser placementUser = placementCellUserRepository.findByEmailIgnoreCaseAndIsActiveTrue(request.email())
                .orElseThrow(() -> new UnauthorizedException("User not found or inactive"));

        if (!passwordEncoder.matches(request.password(), placementUser.getPasswordHash())) {
            throw new UnauthorizedException("Invalid email or password");
        }

        String token = jwtService.generateToken(placementUser.getEmail(), List.of("PLACEMENT_CELL"));
        return new RoleLoginResponse(token, "PLACEMENT_CELL", placementUser.getEmail(), placementUser.getFullName());
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}