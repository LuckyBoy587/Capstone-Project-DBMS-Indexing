package org.example.internshiptrainingplacement.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import org.example.internshiptrainingplacement.dto.ApplicationResponse;
import org.example.internshiptrainingplacement.dto.ApplicationStatusUpdateRequest;
import org.example.internshiptrainingplacement.dto.RecruiterStudentResponse;
import org.example.internshiptrainingplacement.security.JwtAuthenticationFilter;
import org.example.internshiptrainingplacement.security.SecurityConfig;
import org.example.internshiptrainingplacement.service.ApplicationService;
import org.example.internshiptrainingplacement.service.ReadinessService;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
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
import org.springframework.data.domain.Page;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(
    controllers = RecruiterController.class,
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
@Import(RecruiterControllerTest.StubConfig.class)
class RecruiterControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private StubReadinessService readinessService;

    @Autowired
    private StubApplicationService applicationService;

    @TestConfiguration
    static class StubConfig {
        @Bean
        StubReadinessService readinessService() {
            return new StubReadinessService();
        }

        @Bean
        StubApplicationService applicationService() {
            return new StubApplicationService();
        }
    }

    static class StubReadinessService extends ReadinessService {
        String department;
        BigDecimal minScore;
        Integer graduationYear;
        BigDecimal minCgpa;
        int calls;

        StubReadinessService() {
            super(null, null, null, null, null, null, null);
        }

        @Override
        public Page<RecruiterStudentResponse> getRecruiterViewStudents(
                String department,
                BigDecimal minScore,
                Integer graduationYear,
                BigDecimal minCgpa,
                org.springframework.data.domain.Pageable pageable) {
            this.department = department;
            this.minScore = minScore;
            this.graduationYear = graduationYear;
            this.minCgpa = minCgpa;
            this.calls++;
            return Page.empty();
        }
    }

    static class StubApplicationService extends ApplicationService {
        Long applicationId;
        String status;
        String notes;
        int calls;

        StubApplicationService() {
            super(null, null, null, null, null, null);
        }

        @Override
        public ApplicationResponse updateApplicationStatus(Long applicationId, ApplicationStatusUpdateRequest request) {
            this.applicationId = applicationId;
            this.status = request.status();
            this.notes = request.notes();
            this.calls++;
            return null;
        }
    }

    @ParameterizedTest
    @ValueSource(strings = {"/api/recruiter", "/api/v1/recruiter"})
    void getStudentsReturnsOkForBothBasePaths(String basePath) throws Exception {
        mockMvc.perform(get(basePath + "/students")
                .param("department", "CSE")
                .param("minScore", "75.5")
                .param("graduationYear", "2026")
                .param("minCgpa", "8.2"))
            .andExpect(status().isOk());
    }

    @ParameterizedTest
    @ValueSource(strings = {"/api/recruiter", "/api/v1/recruiter"})
    void updateApplicationStatusReturnsOkForBothBasePaths(String basePath) throws Exception {
        mockMvc.perform(patch(basePath + "/applications/{id}/status", 11L)
                .contentType(APPLICATION_JSON)
                .content("{\"status\":\"SHORTLISTED\",\"notes\":\"Looks good\"}"))
            .andExpect(status().isOk());

        assertEquals(11L, applicationService.applicationId);
        assertEquals("SHORTLISTED", applicationService.status);
        assertEquals("Looks good", applicationService.notes);
    }

    @ParameterizedTest
    @ValueSource(strings = {"/api/recruiter", "/api/v1/recruiter"})
    void updateApplicationStatusReturnsBadRequestWhenStatusMissing(String basePath) throws Exception {
        int before = applicationService.calls;
        mockMvc.perform(patch(basePath + "/applications/{id}/status", 11L)
                .contentType(APPLICATION_JSON)
                .content("{\"status\":\"\",\"notes\":\"Invalid\"}"))
            .andExpect(status().isBadRequest());

        assertEquals(before, applicationService.calls);
    }
}
