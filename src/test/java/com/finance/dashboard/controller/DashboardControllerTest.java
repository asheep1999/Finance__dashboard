package com.finance.dashboard.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.finance.dashboard.util.TestTokenHelper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@DisplayName("Dashboard Controller Tests")
class DashboardControllerTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;

    private String viewerToken;
    private String analystToken;
    private String adminToken;

    @BeforeEach
    void setUp() throws Exception {
        viewerToken  = "Bearer " + TestTokenHelper.getToken(mockMvc, objectMapper, "viewer",  "viewer123");
        analystToken = "Bearer " + TestTokenHelper.getToken(mockMvc, objectMapper, "analyst", "analyst123");
        adminToken   = "Bearer " + TestTokenHelper.getToken(mockMvc, objectMapper, "admin",   "admin123");
    }

    @Test
    @DisplayName("VIEWER can access dashboard summary")
    void summary_asViewer_returns200() throws Exception {
        mockMvc.perform(get("/api/dashboard/summary")
                        .header("Authorization", viewerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalIncome").isNumber())
                .andExpect(jsonPath("$.totalExpenses").isNumber())
                .andExpect(jsonPath("$.netBalance").isNumber())
                .andExpect(jsonPath("$.categoryWiseTotals").isMap())
                .andExpect(jsonPath("$.recentActivity").isArray())
                .andExpect(jsonPath("$.monthlyTrend").isArray());
    }

    @Test
    @DisplayName("ANALYST can access dashboard summary")
    void summary_asAnalyst_returns200() throws Exception {
        mockMvc.perform(get("/api/dashboard/summary")
                        .header("Authorization", analystToken))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("ADMIN can access dashboard summary")
    void summary_asAdmin_returns200() throws Exception {
        mockMvc.perform(get("/api/dashboard/summary")
                        .header("Authorization", adminToken))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("Unauthenticated request to dashboard returns 401")
    void summary_noToken_returns401() throws Exception {
        mockMvc.perform(get("/api/dashboard/summary"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("Categories endpoint returns list of strings")
    void categories_asViewer_returnsList() throws Exception {
        mockMvc.perform(get("/api/dashboard/categories")
                        .header("Authorization", viewerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
    }
}
