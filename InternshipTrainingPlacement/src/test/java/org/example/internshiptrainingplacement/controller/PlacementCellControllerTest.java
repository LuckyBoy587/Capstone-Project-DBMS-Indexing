package org.example.internshiptrainingplacement.controller;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.example.internshiptrainingplacement.security.JwtAuthenticationFilter;
import org.example.internshiptrainingplacement.security.SecurityConfig;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.security.oauth2.client.servlet.OAuth2ClientAutoConfiguration;
import org.springframework.boot.autoconfigure.security.servlet.SecurityAutoConfiguration;
import org.springframework.boot.autoconfigure.security.servlet.SecurityFilterAutoConfiguration;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;
import org.springframework.test.web.servlet.MockMvc;

import org.springframework.boot.test.mock.mockito.MockBean;
import org.example.internshiptrainingplacement.service.PlacementDriveService;
import org.example.internshiptrainingplacement.service.PlacementCellApplicationService;
import org.example.internshiptrainingplacement.service.PlacementCellDashboardService;
import org.example.internshiptrainingplacement.dto.PlacementDriveResponse;
import org.example.internshiptrainingplacement.dto.PlacementCellDashboardResponse;
import org.example.internshiptrainingplacement.service.ApplicationRoundProgressService;
import org.springframework.data.domain.PageImpl;
import java.util.List;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(
    controllers = PlacementCellController.class,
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
class PlacementCellControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private PlacementDriveService driveService;

    @MockBean
    private PlacementCellApplicationService applicationService;

    @MockBean
    private PlacementCellDashboardService dashboardService;

    @MockBean
    private ApplicationRoundProgressService roundProgressService;

    @Test
    @DisplayName("GET /api/v1/placement-cell/dashboard returns 200")
    void getDashboardReturnsOk() throws Exception {
        when(dashboardService.getDashboardStats()).thenReturn(new PlacementCellDashboardResponse());
        mockMvc.perform(get("/api/v1/placement-cell/dashboard"))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("POST /api/v1/placement-cell/drives returns 201 with valid payload")
    void createDriveReturnsCreated() throws Exception {
        when(driveService.createDrive(any(), any())).thenReturn(new PlacementDriveResponse());

        String json = """
                {
                  "companyId": 1,
                  "title": "New Drive",
                  "jobRole": "SDE",
                  "jobType": "INTERNSHIP"
                }
                """;
        mockMvc.perform(post("/api/v1/placement-cell/drives")
                        .principal(() -> "admin@example.com")
                        .contentType(org.springframework.http.MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated());
    }

    @Test
    @DisplayName("GET /api/v1/placement-cell/drives returns 200")
    void getAllDrivesReturnsOk() throws Exception {
        when(driveService.getAllDrives(any(), any(), any())).thenReturn(new PageImpl<>(List.of()));
        mockMvc.perform(get("/api/v1/placement-cell/drives"))
                .andExpect(status().isOk());
    }
}
