package org.example.internshiptrainingplacement.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;
import java.util.List;
import org.example.internshiptrainingplacement.dto.ApplicationCreateRequest;
import org.example.internshiptrainingplacement.dto.ApplicationResponse;
import org.example.internshiptrainingplacement.dto.LeetCodeAccountRequest;
import org.example.internshiptrainingplacement.dto.LeetCodeStatusResponse;
import org.example.internshiptrainingplacement.dto.ProgressSyncResponse;
import org.example.internshiptrainingplacement.dto.ReadinessBreakdownResponse;
import org.example.internshiptrainingplacement.dto.ReadinessHistoryItemResponse;
import org.example.internshiptrainingplacement.dto.ReadinessScoreResponse;
import org.example.internshiptrainingplacement.dto.StudentProfileResponse;
import org.example.internshiptrainingplacement.dto.StudentProgressResponse;
import org.example.internshiptrainingplacement.dto.StudentSkillCreateRequest;
import org.example.internshiptrainingplacement.dto.RoundProgressResponse;
import org.example.internshiptrainingplacement.dto.StudentSkillResponse;
import org.example.internshiptrainingplacement.dto.StudentSkillUpdateRequest;
import org.example.internshiptrainingplacement.dto.PlacementDriveResponse;
import org.example.internshiptrainingplacement.security.JwtAuthenticationFilter;
import org.example.internshiptrainingplacement.security.SecurityConfig;
import org.example.internshiptrainingplacement.service.ApplicationService;
import org.example.internshiptrainingplacement.service.ApplicationRoundProgressService;
import org.example.internshiptrainingplacement.service.ProgressService;
import org.example.internshiptrainingplacement.service.ReadinessService;
import org.example.internshiptrainingplacement.service.StudentService;
import org.example.internshiptrainingplacement.service.StudentSkillService;
import org.junit.jupiter.api.BeforeEach;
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
import org.springframework.data.domain.Pageable;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(
    controllers = StudentController.class,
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
@Import(StudentControllerTest.StubConfig.class)
class StudentControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private StubStudentService studentService;

    @Autowired
    private StubProgressService progressService;

    @Autowired
    private StubReadinessService readinessService;

    @Autowired
    private StubApplicationService applicationService;

    @Autowired
    private StubRoundProgressService roundProgressService;

    @Autowired
    private StubStudentSkillService studentSkillService;

    @TestConfiguration
    static class StubConfig {
        @Bean
        StubStudentService studentService() {
            return new StubStudentService();
        }

        @Bean
        StubProgressService progressService() {
            return new StubProgressService();
        }

        @Bean
        StubReadinessService readinessService() {
            return new StubReadinessService();
        }

        @Bean
        StubApplicationService applicationService() {
            return new StubApplicationService();
        }

        @Bean
        StubRoundProgressService roundProgressService() {
            return new StubRoundProgressService();
        }

        @Bean
        StubStudentSkillService studentSkillService() {
            return new StubStudentSkillService();
        }
    }

    static class StubStudentService extends StudentService {
        int getProfileCalls;

        StubStudentService() {
            super(null, null, null, null);
        }

        @Override
        public StudentProfileResponse getMyProfile() {
            getProfileCalls++;
            return null;
        }
    }

    static class StubProgressService extends ProgressService {
        int getProgressCalls;
        int syncCalls;
        int getLeetCodeStatusCalls;
        int linkLeetCodeCalls;

        StubProgressService() {
            super(null, null, null, null, null, null);
        }

        @Override
        public Page<StudentProgressResponse> getMyProgress(Pageable pageable) {
            getProgressCalls++;
            return Page.empty();
        }

        @Override
        public ProgressSyncResponse syncTodayProgress() {
            syncCalls++;
            return null;
        }

        @Override
        public LeetCodeStatusResponse getMyLeetCodeStatus() {
            getLeetCodeStatusCalls++;
            return null;
        }

        @Override
        public LeetCodeStatusResponse linkLeetCodeAccount(LeetCodeAccountRequest request) {
            linkLeetCodeCalls++;
            return null;
        }
    }

    static class StubReadinessService extends ReadinessService {
        int computeCalls;
        int latestCalls;
        int breakdownCalls;
        LocalDate historyFrom;
        LocalDate historyTo;
        int historyCalls;

        StubReadinessService() {
            super(null, null, null, null, null, null, null);
        }

        @Override
        public ReadinessScoreResponse computeMyReadiness() {
            computeCalls++;
            return null;
        }

        @Override
        public ReadinessScoreResponse getMyLatestReadiness() {
            latestCalls++;
            return null;
        }

        @Override
        public ReadinessBreakdownResponse getMyReadinessBreakdown() {
            breakdownCalls++;
            return null;
        }

        @Override
        public List<ReadinessHistoryItemResponse> getMyReadinessHistory(LocalDate from, LocalDate to) {
            historyFrom = from;
            historyTo = to;
            historyCalls++;
            return List.of();
        }
    }

    static class StubApplicationService extends ApplicationService {
        int listCalls;
        int applyCalls;
        Long getOneId;
        int eligibleCalls;

        StubApplicationService() {
            super(null, null, null, null, null);
        }

        @Override
        public Page<ApplicationResponse> getMyApplications(Pageable pageable) {
            listCalls++;
            return Page.empty();
        }

        @Override
        public ApplicationResponse apply(ApplicationCreateRequest request) {
            applyCalls++;
            return null;
        }

        @Override
        public ApplicationResponse getMyApplication(Long applicationId) {
            getOneId = applicationId;
            return null;
        }

        @Override
        public List<PlacementDriveResponse> getEligibleDrives() {
            eligibleCalls++;
            return List.of();
        }
    }

    static class StubRoundProgressService extends ApplicationRoundProgressService {
        int getMyProgressCalls;
        Long getMyProgressApplicationId;

        StubRoundProgressService() {
            super(null, null, null, null);
        }

        @Override
        public List<RoundProgressResponse> getMyApplicationRoundProgress(Long applicationId) {
            getMyProgressCalls++;
            getMyProgressApplicationId = applicationId;
            return List.of();
        }
    }

    static class StubStudentSkillService extends StudentSkillService {
        int listCalls;
        int createCalls;
        Long updateId;
        Long deleteId;

        StubStudentSkillService() {
            super(null, null, null);
        }

        @Override
        public List<StudentSkillResponse> getMySkills() {
            listCalls++;
            return List.of();
        }

        @Override
        public StudentSkillResponse createSkill(StudentSkillCreateRequest request) {
            createCalls++;
            return null;
        }

        @Override
        public StudentSkillResponse updateSkill(Long skillId, StudentSkillUpdateRequest request) {
            updateId = skillId;
            return null;
        }

        @Override
        public void deleteSkill(Long skillId) {
            deleteId = skillId;
        }
    }

    @BeforeEach
    void resetState() {
        studentService.getProfileCalls = 0;
        progressService.getProgressCalls = 0;
        progressService.syncCalls = 0;
        progressService.getLeetCodeStatusCalls = 0;
        progressService.linkLeetCodeCalls = 0;
        readinessService.computeCalls = 0;
        readinessService.latestCalls = 0;
        readinessService.breakdownCalls = 0;
        readinessService.historyCalls = 0;
        readinessService.historyFrom = null;
        readinessService.historyTo = null;
        applicationService.listCalls = 0;
        applicationService.applyCalls = 0;
        applicationService.getOneId = null;
        applicationService.eligibleCalls = 0;
        studentSkillService.listCalls = 0;
        studentSkillService.createCalls = 0;
        studentSkillService.updateId = null;
        studentSkillService.deleteId = null;
    }

    @ParameterizedTest
    @ValueSource(strings = {"/api/student", "/api/v1/students/me"})
    void getMyProfileAtBasePathReturnsOk(String basePath) throws Exception {
        mockMvc.perform(get(basePath))
            .andExpect(status().isOk());

        assertEquals(1, studentService.getProfileCalls);
    }

    @ParameterizedTest
    @ValueSource(strings = {"/api/student", "/api/v1/students/me"})
    void getMyProfileExplicitPathReturnsOk(String basePath) throws Exception {
        mockMvc.perform(get(basePath + "/profile"))
            .andExpect(status().isOk());

        assertEquals(1, studentService.getProfileCalls);
    }

    @ParameterizedTest
    @ValueSource(strings = {"/api/student", "/api/v1/students/me"})
    void getMyProgressReturnsOk(String basePath) throws Exception {
        mockMvc.perform(get(basePath + "/progress"))
            .andExpect(status().isOk());

        assertEquals(1, progressService.getProgressCalls);
    }

    @ParameterizedTest
    @ValueSource(strings = {"/api/student", "/api/v1/students/me"})
    void syncMyProgressReturnsOk(String basePath) throws Exception {
        mockMvc.perform(post(basePath + "/progress/sync"))
            .andExpect(status().isOk());

        assertEquals(1, progressService.syncCalls);
    }

    @ParameterizedTest
    @ValueSource(strings = {"/api/student", "/api/v1/students/me"})
    void computeReadinessReturnsOk(String basePath) throws Exception {
        mockMvc.perform(post(basePath + "/readiness/compute"))
            .andExpect(status().isOk());
    }

    @ParameterizedTest
    @ValueSource(strings = {"/api/student", "/api/v1/students/me"})
    void getLatestReadinessReturnsOk(String basePath) throws Exception {
        mockMvc.perform(get(basePath + "/readiness/latest"))
            .andExpect(status().isOk());
    }

    @ParameterizedTest
    @ValueSource(strings = {"/api/student", "/api/v1/students/me"})
    void getReadinessBreakdownReturnsOk(String basePath) throws Exception {
        mockMvc.perform(get(basePath + "/readiness/breakdown"))
            .andExpect(status().isOk());
    }

    @ParameterizedTest
    @ValueSource(strings = {"/api/student", "/api/v1/students/me"})
    void getReadinessHistoryReturnsOk(String basePath) throws Exception {
        mockMvc.perform(get(basePath + "/readiness/history")
                .param("from", "2025-01-01")
                .param("to", "2025-03-01"))
            .andExpect(status().isOk());
    }

    @ParameterizedTest
    @ValueSource(strings = {"/api/student", "/api/v1/students/me"})
    void getLeetCodeStatusReturnsOk(String basePath) throws Exception {
        mockMvc.perform(get(basePath + "/leetcode/status"))
            .andExpect(status().isOk());

        assertEquals(1, progressService.getLeetCodeStatusCalls);
    }

    @ParameterizedTest
    @ValueSource(strings = {"/api/student", "/api/v1/students/me"})
    void linkLeetCodeReturnsOk(String basePath) throws Exception {
        mockMvc.perform(post(basePath + "/leetcode")
                .contentType(APPLICATION_JSON)
                .content("{\"username\":\"student_lc\"}"))
            .andExpect(status().isOk());

        assertEquals(1, progressService.linkLeetCodeCalls);
    }

    @ParameterizedTest
    @ValueSource(strings = {"/api/student", "/api/v1/students/me"})
    void linkLeetCodeReturnsBadRequestForInvalidPayload(String basePath) throws Exception {
        int before = progressService.linkLeetCodeCalls;
        mockMvc.perform(post(basePath + "/leetcode")
                .contentType(APPLICATION_JSON)
                .content("{\"username\":\"\"}"))
            .andExpect(status().isBadRequest());

        assertEquals(before, progressService.linkLeetCodeCalls);
    }

    @ParameterizedTest
    @ValueSource(strings = {"/api/student", "/api/v1/students/me"})
    void getMyApplicationsReturnsOk(String basePath) throws Exception {
        mockMvc.perform(get(basePath + "/applications"))
            .andExpect(status().isOk());

        assertEquals(1, applicationService.listCalls);
    }

    @ParameterizedTest
    @ValueSource(strings = {"/api/student", "/api/v1/students/me"})
    void applyReturnsOk(String basePath) throws Exception {
        mockMvc.perform(post(basePath + "/applications")
                .contentType(APPLICATION_JSON)
                .content("{\"driveId\":44}"))
            .andExpect(status().isOk());

        assertEquals(1, applicationService.applyCalls);
    }

    @ParameterizedTest
    @ValueSource(strings = {"/api/student", "/api/v1/students/me"})
    void getMyApplicationReturnsOk(String basePath) throws Exception {
        mockMvc.perform(get(basePath + "/applications/{id}", 77L))
            .andExpect(status().isOk());

        assertEquals(77L, applicationService.getOneId);
    }

    @ParameterizedTest
    @ValueSource(strings = {"/api/student", "/api/v1/students/me"})
    void getEligibleDrivesReturnsOk(String basePath) throws Exception {
        mockMvc.perform(get(basePath + "/eligible-drives"))
            .andExpect(status().isOk());

        assertEquals(1, applicationService.eligibleCalls);
    }

    @ParameterizedTest
    @ValueSource(strings = {"/api/student", "/api/v1/students/me"})
    void getSkillsReturnsOk(String basePath) throws Exception {
        mockMvc.perform(get(basePath + "/skills"))
            .andExpect(status().isOk());

        assertEquals(1, studentSkillService.listCalls);
    }

    @ParameterizedTest
    @ValueSource(strings = {"/api/student", "/api/v1/students/me"})
    void createSkillReturnsOk(String basePath) throws Exception {
        mockMvc.perform(post(basePath + "/skills")
                .contentType(APPLICATION_JSON)
                .content("{\"skillName\":\"Java\",\"category\":\"Programming\",\"proficiencyLevel\":3}"))
            .andExpect(status().isOk());

        assertEquals(1, studentSkillService.createCalls);
    }

    @ParameterizedTest
    @ValueSource(strings = {"/api/student", "/api/v1/students/me"})
    void updateSkillReturnsOk(String basePath) throws Exception {
        mockMvc.perform(put(basePath + "/skills/{id}", 7L)
                .contentType(APPLICATION_JSON)
                .content("{\"proficiencyLevel\":2}"))
            .andExpect(status().isOk());

        assertEquals(7L, studentSkillService.updateId);
    }

    @ParameterizedTest
    @ValueSource(strings = {"/api/student", "/api/v1/students/me"})
    void deleteSkillReturnsOk(String basePath) throws Exception {
        mockMvc.perform(delete(basePath + "/skills/{id}", 7L))
            .andExpect(status().isOk());

        assertEquals(7L, studentSkillService.deleteId);
    }
}
