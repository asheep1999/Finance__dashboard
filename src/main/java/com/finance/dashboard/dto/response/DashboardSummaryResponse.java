package com.finance.dashboard.dto.response;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Data
@Builder
public class DashboardSummaryResponse {

    private BigDecimal totalIncome;
    private BigDecimal totalExpenses;
    private BigDecimal netBalance;
    private long totalRecords;

    // Category -> {INCOME: x, EXPENSE: y}
    private Map<String, Map<String, BigDecimal>> categoryWiseTotals;

    // Recent activity
    private List<FinancialRecordResponse> recentActivity;

    // Monthly trend: list of month entries
    private List<MonthlyTrendEntry> monthlyTrend;

    @Data
    @Builder
    public static class MonthlyTrendEntry {
        private int year;
        private int month;
        private String monthLabel;
        private BigDecimal income;
        private BigDecimal expenses;
        private BigDecimal net;
    }
}
