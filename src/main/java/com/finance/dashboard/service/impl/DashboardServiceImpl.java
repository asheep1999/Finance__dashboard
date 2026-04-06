package com.finance.dashboard.service.impl;

import com.finance.dashboard.dto.response.DashboardSummaryResponse;
import com.finance.dashboard.dto.response.DashboardSummaryResponse.MonthlyTrendEntry;
import com.finance.dashboard.dto.response.FinancialRecordResponse;
import com.finance.dashboard.entity.FinancialRecord;
import com.finance.dashboard.entity.TransactionType;
import com.finance.dashboard.repository.FinancialRecordRepository;
import com.finance.dashboard.service.DashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.Month;
import java.time.format.TextStyle;
import java.util.*;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DashboardServiceImpl implements DashboardService {

    private final FinancialRecordRepository recordRepository;
    private final FinancialRecordServiceImpl recordService; // reuse toResponse mapper

    @Override
    public DashboardSummaryResponse getSummary() {

        // ── 1. Top-level totals ──────────────────────────────────────────────
        BigDecimal totalIncome   = recordRepository.sumByType(TransactionType.INCOME);
        BigDecimal totalExpenses = recordRepository.sumByType(TransactionType.EXPENSE);
        BigDecimal netBalance    = totalIncome.subtract(totalExpenses);
        long totalRecords        = recordRepository.findWithFilters(null, null, null, null,
                                        PageRequest.of(0, 1)).getTotalElements();

        // ── 2. Category-wise totals ──────────────────────────────────────────
        // Raw rows: [category (String), type (TransactionType), sum (BigDecimal)]
        List<Object[]> rawCategory = recordRepository.getCategoryWiseTotals();
        Map<String, Map<String, BigDecimal>> categoryWiseTotals = new LinkedHashMap<>();

        for (Object[] row : rawCategory) {
            String category         = (String) row[0];
            TransactionType type    = (TransactionType) row[1];
            BigDecimal sum          = (BigDecimal) row[2];

            categoryWiseTotals
                .computeIfAbsent(category, k -> new LinkedHashMap<>())
                .put(type.name(), sum);
        }

        // ── 3. Recent activity (last 10) ─────────────────────────────────────
        List<FinancialRecord> recentRecords =
                recordRepository.findRecentActivity(PageRequest.of(0, 10));

        List<FinancialRecordResponse> recentActivity =
                recentRecords.stream().map(recordService::toResponse).toList();

        // ── 4. Monthly trend (last 6 months) ─────────────────────────────────
        LocalDate since = LocalDate.now().minusMonths(5).withDayOfMonth(1);
        List<Object[]> rawTrend = recordRepository.getMonthlyTrend(since);

        // Collect into a nested map: year -> month -> {INCOME, EXPENSE}
        Map<String, Map<String, BigDecimal>> trendMap = new LinkedHashMap<>();
        for (Object[] row : rawTrend) {
            int year            = ((Number) row[0]).intValue();
            int month           = ((Number) row[1]).intValue();
            TransactionType type = (TransactionType) row[2];
            BigDecimal sum      = (BigDecimal) row[3];

            String key = year + "-" + String.format("%02d", month);
            trendMap.computeIfAbsent(key, k -> new HashMap<>()).put(type.name(), sum);
        }

        List<MonthlyTrendEntry> monthlyTrend = new ArrayList<>();
        for (Map.Entry<String, Map<String, BigDecimal>> entry : trendMap.entrySet()) {
            String[] parts   = entry.getKey().split("-");
            int year         = Integer.parseInt(parts[0]);
            int month        = Integer.parseInt(parts[1]);
            BigDecimal inc   = entry.getValue().getOrDefault("INCOME",  BigDecimal.ZERO);
            BigDecimal exp   = entry.getValue().getOrDefault("EXPENSE", BigDecimal.ZERO);

            monthlyTrend.add(MonthlyTrendEntry.builder()
                    .year(year)
                    .month(month)
                    .monthLabel(Month.of(month).getDisplayName(TextStyle.SHORT, Locale.ENGLISH) + " " + year)
                    .income(inc)
                    .expenses(exp)
                    .net(inc.subtract(exp))
                    .build());
        }

        // Sort ascending by year then month
        monthlyTrend.sort(Comparator.comparingInt(MonthlyTrendEntry::getYear)
                .thenComparingInt(MonthlyTrendEntry::getMonth));

        return DashboardSummaryResponse.builder()
                .totalIncome(totalIncome)
                .totalExpenses(totalExpenses)
                .netBalance(netBalance)
                .totalRecords(totalRecords)
                .categoryWiseTotals(categoryWiseTotals)
                .recentActivity(recentActivity)
                .monthlyTrend(monthlyTrend)
                .build();
    }
}
