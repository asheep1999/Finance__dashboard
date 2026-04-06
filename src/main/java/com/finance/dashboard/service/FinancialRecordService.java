package com.finance.dashboard.service;

import com.finance.dashboard.dto.request.CreateRecordRequest;
import com.finance.dashboard.dto.request.UpdateRecordRequest;
import com.finance.dashboard.dto.response.FinancialRecordResponse;
import com.finance.dashboard.dto.response.PageResponse;
import com.finance.dashboard.entity.TransactionType;

import java.time.LocalDate;

public interface FinancialRecordService {

    FinancialRecordResponse createRecord(CreateRecordRequest request, String username);

    FinancialRecordResponse getRecordById(Long id);

    PageResponse<FinancialRecordResponse> getRecords(
            TransactionType type,
            String category,
            LocalDate startDate,
            LocalDate endDate,
            int page,
            int size
    );

    FinancialRecordResponse updateRecord(Long id, UpdateRecordRequest request);

    void deleteRecord(Long id);
}
