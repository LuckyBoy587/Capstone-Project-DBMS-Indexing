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

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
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

    @Test
    @DisplayName("POST /api/v1/placement-cell/opportunities returns 200")
    void createOpportunityReturnsOk() throws Exception {
        mockMvc.perform(post("/api/v1/placement-cell/opportunities"))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("GET /api/v1/placement-cell/opportunities returns 200")
    void listOpportunitiesReturnsOk() throws Exception {
        mockMvc.perform(get("/api/v1/placement-cell/opportunities"))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("GET /api/v1/placement-cell/applications returns 200")
    void listAllApplicationsReturnsOk() throws Exception {
        mockMvc.perform(get("/api/v1/placement-cell/applications"))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("GET /api/v1/placement-cell/analytics/stats returns 200")
    void getStatsReturnsOk() throws Exception {
        mockMvc.perform(get("/api/v1/placement-cell/analytics/stats"))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("PATCH /api/v1/placement-cell/applications/{id}/verify returns 200")
    void verifyApplicationReturnsOk() throws Exception {
        mockMvc.perform(patch("/api/v1/placement-cell/applications/{id}/verify", 1L))
                .andExpect(status().isOk());
    }
}
