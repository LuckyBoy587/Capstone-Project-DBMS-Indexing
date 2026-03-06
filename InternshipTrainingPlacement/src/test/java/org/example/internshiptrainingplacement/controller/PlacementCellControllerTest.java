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
import org.example.internshiptrainingplacement.repository.OpportunityRepository;
import org.example.internshiptrainingplacement.repository.ApplicationRepository;
import org.example.internshiptrainingplacement.repository.CompanyRepository;
import org.example.internshiptrainingplacement.entity.Company;
import org.example.internshiptrainingplacement.entity.Opportunity;
import java.util.Optional;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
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

    @MockBean
    private OpportunityRepository opportunityRepository;

    @MockBean
    private ApplicationRepository applicationRepository;

    @MockBean
    private CompanyRepository companyRepository;

    @Test
    @DisplayName("POST /api/v1/placement-cell/opportunities returns 200 with valid payload")
    void createOpportunityReturnsOk() throws Exception {
        Company mockCompany = new Company();
        mockCompany.setCompanyId(1L);
        mockCompany.setCompanyName("Test Company");

        when(companyRepository.findById(1L)).thenReturn(Optional.of(mockCompany));
        when(opportunityRepository.save(any(Opportunity.class))).thenAnswer(i -> i.getArguments()[0]);

        String json = """
                {
                  "companyId": 1,
                  "title": "New Internship",
                  "minCgpa": 8.0,
                  "minReadinessScore": 70.0,
                  "deadline": "2026-12-31T23:59:59"
                }
                """;
        mockMvc.perform(post("/api/v1/placement-cell/opportunities")
                        .contentType(org.springframework.http.MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("GET /api/v1/placement-cell/opportunities returns 200")
    void listOpportunitiesReturnsOk() throws Exception {
        when(opportunityRepository.findAll(any(org.springframework.data.domain.Sort.class))).thenReturn(new java.util.ArrayList<>());
        mockMvc.perform(get("/api/v1/placement-cell/opportunities"))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("GET /api/v1/placement-cell/applications returns 200")
    void listAllApplicationsReturnsOk() throws Exception {
        when(applicationRepository.findAll(any(org.springframework.data.domain.Sort.class))).thenReturn(new java.util.ArrayList<>());
        mockMvc.perform(get("/api/v1/placement-cell/applications"))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("GET /api/v1/placement-cell/analytics/stats returns 200")
    void getStatsReturnsOk() throws Exception {
        when(applicationRepository.findAll()).thenReturn(new java.util.ArrayList<>());
        when(opportunityRepository.findAll()).thenReturn(new java.util.ArrayList<>());
        when(companyRepository.findAll()).thenReturn(new java.util.ArrayList<>());
        mockMvc.perform(get("/api/v1/placement-cell/analytics/stats"))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("PATCH /api/v1/placement-cell/applications/{id}/verify returns 200")
    void verifyApplicationReturnsOk() throws Exception {
        org.example.internshiptrainingplacement.entity.Application mockApp = new org.example.internshiptrainingplacement.entity.Application();
        mockApp.setApplicationId(1L);
        when(applicationRepository.findById(1L)).thenReturn(Optional.of(mockApp));
        when(applicationRepository.save(any())).thenReturn(mockApp);

        mockMvc.perform(patch("/api/v1/placement-cell/applications/{id}/verify", 1L))
                .andExpect(status().isOk());
    }
}
