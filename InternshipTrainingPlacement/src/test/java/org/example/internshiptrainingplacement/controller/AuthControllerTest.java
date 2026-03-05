package org.example.internshiptrainingplacement.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.example.internshiptrainingplacement.dto.AuthLoginResponse;
import org.example.internshiptrainingplacement.dto.GoogleTokenVerifyResponse;
import org.example.internshiptrainingplacement.dto.StudentRegisterRequest;
import org.example.internshiptrainingplacement.dto.auth.EmailPasswordLoginRequest;
import org.example.internshiptrainingplacement.dto.auth.RoleLoginResponse;
import org.example.internshiptrainingplacement.security.JwtAuthenticationFilter;
import org.example.internshiptrainingplacement.security.SecurityConfig;
import org.example.internshiptrainingplacement.service.AuthService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.security.oauth2.client.servlet.OAuth2ClientAutoConfiguration;
import org.springframework.boot.autoconfigure.security.servlet.SecurityAutoConfiguration;
import org.springframework.boot.autoconfigure.security.servlet.SecurityFilterAutoConfiguration;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(
    controllers = AuthController.class,
    excludeAutoConfiguration = {
        SecurityAutoConfiguration.class,
        SecurityFilterAutoConfiguration.class,
        OAuth2ClientAutoConfiguration.class
    },
    excludeFilters = {
        @ComponentScan.Filter(type = FilterType.ASSIGNABLE_TYPE, classes = SecurityConfig.class),
        @ComponentScan.Filter(type = FilterType.ASSIGNABLE_TYPE, classes = JwtAuthenticationFilter.class)
    }
)
@AutoConfigureMockMvc(addFilters = false)
@Import(AuthControllerTest.StubConfig.class)
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private StubAuthService authService;

    @TestConfiguration
    static class StubConfig {
        @Bean
        StubAuthService authService() {
            return new StubAuthService();
        }
    }

    static class StubAuthService extends AuthService {
        String githubCode;
        String googleToken;
        String collegeEmailToken;
        int registerStudentCalls;
        int facultyLoginCalls;
        int placementLoginCalls;

        StubAuthService() {
            super(null, null, null, null, null, null, null);
        }

        @Override
        public AuthLoginResponse loginWithGithub(String code) {
            this.githubCode = code;
            return null;
        }

        @Override
        public GoogleTokenVerifyResponse verifyGoogleToken(String idTokenString) {
            this.googleToken = idTokenString;
            return null;
        }

        @Override
        public AuthLoginResponse registerStudent(StudentRegisterRequest request) {
            this.registerStudentCalls++;
            return null;
        }

        @Override
        public AuthLoginResponse loginWithCollegeEmail(String idTokenString) {
            this.collegeEmailToken = idTokenString;
            return null;
        }

        @Override
        public RoleLoginResponse loginFacultyMentor(EmailPasswordLoginRequest request) {
            this.facultyLoginCalls++;
            return null;
        }

        @Override
        public RoleLoginResponse loginPlacementCell(EmailPasswordLoginRequest request) {
            this.placementLoginCalls++;
            return null;
        }
    }

    @Test
    @DisplayName("POST /api/auth/github/login returns 200 and forwards code")
    void githubLoginReturnsOk() throws Exception {
        mockMvc.perform(post("/api/auth/github/login")
                .contentType(APPLICATION_JSON)
                .content("{\"code\":\"gh-code\"}"))
            .andExpect(status().isOk());

        assertEquals("gh-code", authService.githubCode);
    }

    @Test
    @DisplayName("POST /api/auth/verify-google returns 200 and forwards token")
    void verifyGoogleReturnsOk() throws Exception {
        mockMvc.perform(post("/api/auth/verify-google")
                .contentType(APPLICATION_JSON)
                .content("{\"token\":\"google-token\"}"))
            .andExpect(status().isOk());

        assertEquals("google-token", authService.googleToken);
    }

    @Test
    @DisplayName("POST /api/auth/register-student returns 200 and forwards payload")
    void registerStudentReturnsOk() throws Exception {
        mockMvc.perform(post("/api/auth/register-student")
                .contentType(APPLICATION_JSON)
                .content("{\"fullName\":\"Student One\",\"collegeRollNo\":\"22CS001\"}"))
            .andExpect(status().isOk());

        assertEquals(1, authService.registerStudentCalls);
    }

    @Test
    @DisplayName("POST /api/auth/college-email/login returns 200 and forwards token")
    void collegeEmailLoginReturnsOk() throws Exception {
        mockMvc.perform(post("/api/auth/college-email/login")
                .contentType(APPLICATION_JSON)
                .content("{\"token\":\"college-token\"}"))
            .andExpect(status().isOk());

        assertEquals("college-token", authService.collegeEmailToken);
    }

    @Test
    @DisplayName("POST /api/auth/faculty-mentor/login returns 200 for valid email/password")
    void facultyMentorLoginReturnsOk() throws Exception {
        mockMvc.perform(post("/api/auth/faculty-mentor/login")
                .contentType(APPLICATION_JSON)
                .content("{\"email\":\"faculty@skcet.ac.in\",\"password\":\"Secret123\"}"))
            .andExpect(status().isOk());

        assertEquals(1, authService.facultyLoginCalls);
    }

    @Test
    @DisplayName("POST /api/auth/faculty-mentor/login returns 400 for invalid payload")
    void facultyMentorLoginReturnsBadRequestForInvalidPayload() throws Exception {
        int before = authService.facultyLoginCalls;
        mockMvc.perform(post("/api/auth/faculty-mentor/login")
                .contentType(APPLICATION_JSON)
                .content("{\"email\":\"not-an-email\",\"password\":\"\"}"))
            .andExpect(status().isBadRequest());

        assertEquals(before, authService.facultyLoginCalls);
    }

    @Test
    @DisplayName("POST /api/auth/placement-cell/login returns 200 for valid email/password")
    void placementCellLoginReturnsOk() throws Exception {
        mockMvc.perform(post("/api/auth/placement-cell/login")
                .contentType(APPLICATION_JSON)
                .content("{\"email\":\"placement@skcet.ac.in\",\"password\":\"Secret123\"}"))
            .andExpect(status().isOk());

        assertEquals(1, authService.placementLoginCalls);
    }

    @Test
    @DisplayName("POST /api/auth/placement-cell/login returns 400 for invalid payload")
    void placementCellLoginReturnsBadRequestForInvalidPayload() throws Exception {
        int before = authService.placementLoginCalls;
        mockMvc.perform(post("/api/auth/placement-cell/login")
                .contentType(APPLICATION_JSON)
                .content("{\"email\":\"\",\"password\":\"\"}"))
            .andExpect(status().isBadRequest());

        assertEquals(before, authService.placementLoginCalls);
    }
}
