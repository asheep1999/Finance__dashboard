package com.finance.dashboard.config;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import com.finance.dashboard.entity.FinancialRecord;
import com.finance.dashboard.entity.Role;
import com.finance.dashboard.entity.TransactionType;
import com.finance.dashboard.entity.User;
import com.finance.dashboard.repository.FinancialRecordRepository;
import com.finance.dashboard.repository.UserRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final FinancialRecordRepository recordRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        seedUsers();
        seedFinancialRecords();
        log.info("=== Data seeding complete ===");
        log.info("Default users: admin/admin123 | analyst/analyst123 | viewer/viewer123");
    }

    private void seedUsers() {
        if (userRepository.count() > 0) return;

        userRepository.save(User.builder()
                .username("admin")
                .email("admin@finance.com")
                .password(passwordEncoder.encode("admin123"))
                .role(Role.ADMIN)
                .active(true)
                .build());

        userRepository.save(User.builder()
                .username("analyst")
                .email("analyst@finance.com")
                .password(passwordEncoder.encode("analyst123"))
                .role(Role.ANALYST)
                .active(true)
                .build());

        userRepository.save(User.builder()
                .username("viewer")
                .email("viewer@finance.com")
                .password(passwordEncoder.encode("viewer123"))
                .role(Role.VIEWER)
                .active(true)
                .build());

        log.info("Seeded 3 default users.");
    }

    private void seedFinancialRecords() {
        if (recordRepository.count() > 0) return;

        User admin = userRepository.findByUsername("admin").orElseThrow();
        LocalDate now = LocalDate.now();

        Object[][] records = {
            // amount, type, category, date, notes
            {"85000.00", TransactionType.INCOME,  "Salary",       now.minusDays(2),  "Monthly salary"},
            {"12000.00", TransactionType.INCOME,  "Freelance",    now.minusDays(5),  "Freelance project payment"},
            {"3500.00",  TransactionType.EXPENSE, "Rent",         now.minusDays(1),  "Monthly rent"},
            {"1800.00",  TransactionType.EXPENSE, "Utilities",    now.minusDays(3),  "Electricity and water"},
            {"4200.00",  TransactionType.EXPENSE, "Groceries",    now.minusDays(4),  "Monthly groceries"},
            {"9500.00",  TransactionType.EXPENSE, "Travel",       now.minusDays(10), "Business travel"},
            {"25000.00", TransactionType.INCOME,  "Investment",   now.minusDays(15), "Dividend payout"},
            {"6000.00",  TransactionType.EXPENSE, "Software",     now.minusDays(20), "Annual subscriptions"},
            {"72000.00", TransactionType.INCOME,  "Salary",       now.minusMonths(1), "Previous month salary"},
            {"2100.00",  TransactionType.EXPENSE, "Dining",       now.minusMonths(1).plusDays(5), "Team dinner"},
            {"15000.00", TransactionType.INCOME,  "Freelance",    now.minusMonths(1).plusDays(10), "Consulting"},
            {"8000.00",  TransactionType.EXPENSE, "Equipment",    now.minusMonths(1).plusDays(12), "Office equipment"},
            {"72000.00", TransactionType.INCOME,  "Salary",       now.minusMonths(2), "Month -2 salary"},
            {"3200.00",  TransactionType.EXPENSE, "Rent",         now.minusMonths(2).plusDays(1), "Rent"},
            {"5500.00",  TransactionType.EXPENSE, "Marketing",    now.minusMonths(2).plusDays(8), "Ad campaigns"},
            {"18000.00", TransactionType.INCOME,  "Investment",   now.minusMonths(2).plusDays(20), "Stock gains"},
        };

        for (Object[] r : records) {
            recordRepository.save(FinancialRecord.builder()
                    .amount(new BigDecimal((String) r[0]))
                    .type((TransactionType) r[1])
                    .category((String) r[2])
                    .date((LocalDate) r[3])
                    .notes((String) r[4])
                    .createdBy(admin)
                    .deleted(false)
                    .build());
        }

        log.info("Seeded {} financial records.", records.length);
    }
}
