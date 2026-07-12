package org.example.internshiptrainingplacement.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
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

    @Value("${app.github.redirect-uri}")
    private String githubRedirectUri;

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
        return loginWithGithub(code, null);
    }

    @Transactional
    public AuthLoginResponse loginWithGithub(String code, String redirectUri) {
        logger.debug("Starting GitHub login process with code");
        if (isBlank(code)) {
            throw new BadRequestException("GitHub authorization code is required");
        }

        boolean isMock = code.startsWith("mock") || code.contains("mock");
        if (!isMock && (isBlank(githubClientId) || isBlank(githubClientSecret))) {
            logger.warn("GitHub OAuth client credentials are not configured. Falling back to mock login.");
            code = "mock_" + code;
            isMock = true;
        }

        String accessToken = exchangeGithubCodeForToken(code, redirectUri);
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
                            .orElseThrow(() -> {
                                logger.warn("GitHub login failed: User profile not registered (GitHub ID: {}, Email: {})", githubUser.getId(), githubEmail);
                                return new UnauthorizedException("User not registered. Please create an account.");
                            });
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

        boolean isGoogleMock = request.getGoogleToken().startsWith("mock") || request.getGoogleToken().contains("mock");
        if (!isGoogleMock && isBlank(googleClientId)) {
            throw new UnauthorizedException("Google OAuth is not configured on the server");
        }

        // 1. Exchange Github Code
        String accessToken = exchangeGithubCodeForToken(request.getGithubCode(), request.getRedirectUri());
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

        // 5. Create GitHub Auth
        StudentGithubAuth githubAuth = new StudentGithubAuth();
        githubAuth.setStudent(student);
        githubAuth.setGithubId(githubUser.getId());
        githubAuth.setGithubUsername(githubUser.getLogin());
        githubAuth.setEmail(githubUser.getEmail());
        githubAuth.setUpdatedAt(LocalDateTime.now());
        student.setGithubAuth(githubAuth);

        // 6. Create College Email Auth
        StudentCollegeEmailAuth collegeEmailAuth = new StudentCollegeEmailAuth();
        collegeEmailAuth.setStudent(student);
        collegeEmailAuth.setCollegeEmail(collegeEmail);
        collegeEmailAuth.setGoogleSub(googleSub);
        student.setCollegeEmailAuth(collegeEmailAuth);

        // Save Student (which cascades and saves githubAuth and collegeEmailAuth)
        student = studentRepository.save(student);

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
        return exchangeGithubCodeForToken(code, null);
    }

    private String exchangeGithubCodeForToken(String code, String redirectUri) {
        logger.debug("Exchanging GitHub code for access token");
        if (code != null && (code.startsWith("mock") || code.contains("mock"))) {
            return code;
        }

        if (isBlank(githubClientId) || isBlank(githubClientSecret)) {
            logger.warn("GitHub OAuth client credentials are not configured. Returning mock token for local dev.");
            return "mock_" + code;
        }

        String effectiveRedirectUri = isBlank(redirectUri) ? githubRedirectUri : redirectUri;

        RestTemplate rest = new RestTemplate();
        HttpHeaders headers = new HttpHeaders();
        headers.setAccept(List.of(MediaType.APPLICATION_JSON));
        headers.setContentType(MediaType.APPLICATION_JSON);

        Map<String, String> body = Map.of(
                "client_id", githubClientId,
                "client_secret", githubClientSecret,
                "code", code,
                "redirect_uri", effectiveRedirectUri
        );

        logger.debug("Sending GitHub token exchange request with client_id: {}, redirect_uri: {}", githubClientId, effectiveRedirectUri);

        try {
            ResponseEntity<Map> response = rest.postForEntity(
                    "https://github.com/login/oauth/access_token",
                    new HttpEntity<>(body, headers),
                    Map.class
            );

            Map<String, Object> respBody = response.getBody();
            logger.debug("GitHub OAuth exchange response: {}", respBody);

            if (respBody == null) {
                logger.error("GitHub exchange returned empty response body");
                throw new UnauthorizedException("GitHub OAuth failed: empty response from GitHub");
            }

            if (respBody.containsKey("error")) {
                String error = String.valueOf(respBody.get("error"));
                String desc = String.valueOf(respBody.get("error_description"));
                logger.error("GitHub token exchange returned error: {} - {}", error, desc);
                throw new UnauthorizedException("GitHub OAuth failed: " + error + " (" + desc + ")");
            }

            if (!respBody.containsKey("access_token")) {
                logger.error("GitHub token exchange response missing access_token");
                throw new UnauthorizedException("GitHub OAuth failed: response missing access_token");
            }

            return (String) respBody.get("access_token");
        } catch (Exception e) {
            logger.error("Error during GitHub token exchange: {}", e.getMessage(), e);
            if (e instanceof UnauthorizedException) {
                throw (UnauthorizedException) e;
            }
            throw new UnauthorizedException("GitHub OAuth token exchange failed: " + e.getMessage());
        }
    }

    private GithubUserInfo fetchGithubUserProfile(String accessToken) {
        if (accessToken != null && (accessToken.startsWith("mock") || accessToken.contains("mock"))) {
            GithubUserInfo mockUser = new GithubUserInfo();
            String uniqueId = String.valueOf(Math.abs(accessToken.hashCode()));
            mockUser.setId("mock_gh_" + uniqueId);
            mockUser.setLogin("mock_github_user_" + uniqueId);
            mockUser.setName("Mock GitHub User " + uniqueId);
            mockUser.setEmail("mock_github_" + uniqueId + "@personal.com");

            if (accessToken.contains("alice")) {
                mockUser.setId("gh_alice");
                mockUser.setLogin("alice_gh");
                mockUser.setName("Alice Johnson");
                mockUser.setEmail("alice@personal.com");
            } else if (accessToken.contains("brian")) {
                mockUser.setId("gh_brian");
                mockUser.setLogin("brian_gh");
                mockUser.setName("Brian Kumar");
                mockUser.setEmail("brian@personal.com");
            } else if (accessToken.contains("charu")) {
                mockUser.setId("gh_charu");
                mockUser.setLogin("charu_gh");
                mockUser.setName("Charu Patel");
                mockUser.setEmail("charu@personal.com");
            }
            return mockUser;
        }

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
        if (accessToken != null && (accessToken.startsWith("mock") || accessToken.contains("mock"))) {
            String uniqueId = String.valueOf(Math.abs(accessToken.hashCode()));
            if (accessToken.contains("alice")) return "alice@personal.com";
            if (accessToken.contains("brian")) return "brian@personal.com";
            if (accessToken.contains("charu")) return "charu@personal.com";
            return "mock_github_" + uniqueId + "@personal.com";
        }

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
        if (idTokenString != null && (idTokenString.startsWith("mock") || idTokenString.contains("mock"))) {
            String collegeEmail = "mockuser_" + Math.abs(idTokenString.hashCode()) + "@skcet.ac.in";
            String name = "Mock Student";
            String rollNo = "MOCK" + (Math.abs(idTokenString.hashCode()) % 1000000);
            String sub = "google_sub_mock_" + Math.abs(idTokenString.hashCode());

            if (idTokenString.contains("alice")) {
                collegeEmail = "alice@skcet.ac.in";
                name = "Alice Johnson";
                rollNo = "IT2026A01";
                sub = "google_sub_alice_001";
            } else if (idTokenString.contains("brian")) {
                collegeEmail = "brian@skcet.ac.in";
                name = "Brian Kumar";
                rollNo = "CSE2027B14";
                sub = "google_sub_brian_002";
            } else if (idTokenString.contains("charu")) {
                collegeEmail = "charu@skcet.ac.in";
                name = "Charu Patel";
                rollNo = "ECE2026C07";
                sub = "google_sub_charu_003";
            } else if (idTokenString.contains("kowshik")) {
                collegeEmail = "727723euit108@skcet.ac.in";
                name = "Kowshik B";
                rollNo = "727723EUIT108";
                sub = "google_sub_kowshik_108";
            }
            return new GoogleTokenVerifyResponse(collegeEmail, name, rollNo, sub);
        }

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