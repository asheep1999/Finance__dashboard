package com.finance.dashboard.controller;

import com.finance.dashboard.dto.response.DashboardSummaryResponse;
import com.finance.dashboard.repository.FinancialRecordRepository;
import com.finance.dashboard.service.DashboardService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
@Tag(name = "Dashboard", description = "Summary analytics accessible by all authenticated roles")
public class DashboardController {

    private final DashboardService dashboardService;
    private final FinancialRecordRepository recordRepository;

    @GetMapping("/summary")
    @PreAuthorize("hasAnyRole('VIEWER', 'ANALYST', 'ADMIN')")
    @Operation(
        summary = "Full dashboard summary",
        description = "Returns total income, total expenses, net balance, category-wise breakdown, " +
                      "recent 10 transactions, and monthly trends for the last 6 months. " +
                      "Accessible by VIEWER, ANALYST, and ADMIN."
    )
    public ResponseEntity<DashboardSummaryResponse> getSummary() {
        return ResponseEntity.ok(dashboardService.getSummary());
    }

    @GetMapping("/categories")
    @PreAuthorize("hasAnyRole('VIEWER', 'ANALYST', 'ADMIN')")
    @Operation(summary = "List all distinct categories present in financial records")
    public ResponseEntity<List<String>> getCategories() {
        return ResponseEntity.ok(recordRepository.findDistinctCategories());
    }
}
