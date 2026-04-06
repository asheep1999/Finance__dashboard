package com.finance.dashboard.repository;

import com.finance.dashboard.entity.FinancialRecord;
import com.finance.dashboard.entity.TransactionType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface FinancialRecordRepository extends JpaRepository<FinancialRecord, Long> {

    Optional<FinancialRecord> findByIdAndDeletedFalse(Long id);

    // Paginated listing with filters (soft-delete aware)
    @Query("""
        SELECT r FROM FinancialRecord r
        WHERE r.deleted = false
          AND (:type IS NULL OR r.type = :type)
          AND (:category IS NULL OR LOWER(r.category) = LOWER(:category))
          AND (:startDate IS NULL OR r.date >= :startDate)
          AND (:endDate IS NULL OR r.date <= :endDate)
        ORDER BY r.date DESC
        """)
    Page<FinancialRecord> findWithFilters(
            @Param("type") TransactionType type,
            @Param("category") String category,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate,
            Pageable pageable
    );

    // Sum by type (for dashboard totals)
    @Query("SELECT COALESCE(SUM(r.amount), 0) FROM FinancialRecord r WHERE r.deleted = false AND r.type = :type")
    BigDecimal sumByType(@Param("type") TransactionType type);

    // Category-wise totals
    @Query("""
        SELECT r.category, r.type, COALESCE(SUM(r.amount), 0)
        FROM FinancialRecord r
        WHERE r.deleted = false
        GROUP BY r.category, r.type
        ORDER BY r.category
        """)
    List<Object[]> getCategoryWiseTotals();

    // Monthly trend (year-month + type + sum)
    @Query("""
        SELECT YEAR(r.date), MONTH(r.date), r.type, COALESCE(SUM(r.amount), 0)
        FROM FinancialRecord r
        WHERE r.deleted = false
          AND r.date >= :since
        GROUP BY YEAR(r.date), MONTH(r.date), r.type
        ORDER BY YEAR(r.date), MONTH(r.date)
        """)
    List<Object[]> getMonthlyTrend(@Param("since") LocalDate since);

    // Recent records (not deleted)
    @Query("SELECT r FROM FinancialRecord r WHERE r.deleted = false ORDER BY r.createdAt DESC")
    List<FinancialRecord> findRecentActivity(Pageable pageable);

    // Distinct categories
    @Query("SELECT DISTINCT r.category FROM FinancialRecord r WHERE r.deleted = false ORDER BY r.category")
    List<String> findDistinctCategories();
}
