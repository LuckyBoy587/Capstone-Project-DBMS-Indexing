package org.example.internshiptrainingplacement.controller;

import org.example.internshiptrainingplacement.dto.AuthLoginResponse;
import org.example.internshiptrainingplacement.dto.StudentRegisterRequest;
import org.example.internshiptrainingplacement.dto.auth.EmailPasswordLoginRequest;
import org.example.internshiptrainingplacement.dto.auth.RoleLoginResponse;
import org.example.internshiptrainingplacement.dto.DepartmentCatalogResponse;
import org.example.internshiptrainingplacement.service.AuthService;
import org.example.internshiptrainingplacement.service.DepartmentCatalogService;
import org.example.internshiptrainingplacement.dto.GoogleTokenVerifyResponse;
import java.util.List;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private static final Logger logger = LoggerFactory.getLogger(AuthController.class);

    private final AuthService authService;
    private final DepartmentCatalogService departmentCatalogService;

    public AuthController(AuthService authService,
                          DepartmentCatalogService departmentCatalogService) {
        this.authService = authService;
        this.departmentCatalogService = departmentCatalogService;
    }

    @PostMapping("/github/login")
    public AuthLoginResponse githubLogin(@RequestBody Map<String, String> request) {
        logger.debug("Processing GitHub login request");
        String code = request.get("code");
        String redirectUri = request.get("redirectUri");
        return authService.loginWithGithub(code, redirectUri);
    }

    @PostMapping("/verify-google")
    public GoogleTokenVerifyResponse verifyGoogle(@RequestBody Map<String, String> request) {
        logger.debug("Processing Google token verification request");
        String token = request.get("token");
        return authService.verifyGoogleToken(token);
    }

    @PostMapping("/register-student")
    public AuthLoginResponse registerStudent(@RequestBody StudentRegisterRequest request) {
        logger.debug("Processing student registration request");
        return authService.registerStudent(request);
    }

    @PostMapping("/college-email/login")
    public AuthLoginResponse collegeEmailLogin(@RequestBody Map<String, String> request) {
        logger.debug("Processing college email login request");
        String token = request.get("token");
        return authService.loginWithCollegeEmail(token);
    }

    @PostMapping("/faculty-mentor/login")
    public RoleLoginResponse facultyMentorLogin(@Valid @RequestBody EmailPasswordLoginRequest request) {
        logger.debug("Processing faculty mentor email/password login request");
        return authService.loginFacultyMentor(request);
    }

    @PostMapping("/placement-cell/login")
    public RoleLoginResponse placementCellLogin(@Valid @RequestBody EmailPasswordLoginRequest request) {
        logger.debug("Processing placement cell email/password login request");
        return authService.loginPlacementCell(request);
    }

    @GetMapping("/departments")
    public List<DepartmentCatalogResponse> getDepartments() {
        return departmentCatalogService.getActiveDepartments();
    }
}
