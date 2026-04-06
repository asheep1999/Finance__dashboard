package com.finance.dashboard.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.finance.dashboard.dto.request.CreateRecordRequest;
import com.finance.dashboard.entity.TransactionType;
import com.finance.dashboard.util.TestTokenHelper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@DisplayName("Financial Record Controller Tests")
class FinancialRecordControllerTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;

    private String adminToken;
    private String analystToken;
    private String viewerToken;

    @BeforeEach
    void setUp() throws Exception {
        adminToken   = "Bearer " + TestTokenHelper.getToken(mockMvc, objectMapper, "admin",   "admin123");
        analystToken = "Bearer " + TestTokenHelper.getToken(mockMvc, objectMapper, "analyst", "analyst123");
        viewerToken  = "Bearer " + TestTokenHelper.getToken(mockMvc, objectMapper, "viewer",  "viewer123");
    }

    @Test
    @DisplayName("ADMIN can create a financial record")
    void createRecord_asAdmin_returns201() throws Exception {
        CreateRecordRequest req = new CreateRecordRequest();
        req.setAmount(new BigDecimal("5000.00"));
        req.setType(TransactionType.INCOME);
        req.setCategory("Bonus");
        req.setDate(LocalDate.now());
        req.setNotes("Annual bonus");

        mockMvc.perform(post("/api/records")
                        .header("Authorization", adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.category").value("Bonus"))
                .andExpect(jsonPath("$.type").value("INCOME"));
    }

    @Test
    @DisplayName("ANALYST cannot create a financial record (403)")
    void createRecord_asAnalyst_returns403() throws Exception {
        CreateRecordRequest req = new CreateRecordRequest();
        req.setAmount(new BigDecimal("1000.00"));
        req.setType(TransactionType.EXPENSE);
        req.setCategory("Test");
        req.setDate(LocalDate.now());

        mockMvc.perform(post("/api/records")
                        .header("Authorization", analystToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("VIEWER cannot access records list (403)")
    void getRecords_asViewer_returns403() throws Exception {
        mockMvc.perform(get("/api/records")
                        .header("Authorization", viewerToken))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("ANALYST can list records")
    void getRecords_asAnalyst_returns200() throws Exception {
        mockMvc.perform(get("/api/records")
                        .header("Authorization", analystToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.page").value(0))
                .andExpect(jsonPath("$.totalElements").isNumber());
    }

    @Test
    @DisplayName("Records can be filtered by type")
    void getRecords_filteredByType_returnsFilteredResults() throws Exception {
        mockMvc.perform(get("/api/records?type=INCOME")
                        .header("Authorization", analystToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].type").value("INCOME"));
    }

    @Test
    @DisplayName("Create record with negative amount returns 400")
    void createRecord_negativeAmount_returns400() throws Exception {
        CreateRecordRequest req = new CreateRecordRequest();
        req.setAmount(new BigDecimal("-100.00"));
        req.setType(TransactionType.EXPENSE);
        req.setCategory("Bad");
        req.setDate(LocalDate.now());

        mockMvc.perform(post("/api/records")
                        .header("Authorization", adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Unauthenticated request returns 401")
    void getRecords_noToken_returns401() throws Exception {
        mockMvc.perform(get("/api/records"))
                .andExpect(status().isUnauthorized());
    }
}
