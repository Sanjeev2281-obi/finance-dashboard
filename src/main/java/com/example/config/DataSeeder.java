package com.example.config;


import com.example.entity.FinancialRecord;
import com.example.entity.User;
import com.example.repository.FinancialRecordRepository;
import com.example.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import java.math.BigDecimal;
import java.time.LocalDate;

@Component
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final FinancialRecordRepository recordRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        if (userRepository.count() > 0) return;

        User admin = userRepository.save(User.builder()
                .username("admin").password(passwordEncoder.encode("admin123"))
                .role(User.Role.ADMIN).build());

        User analyst = userRepository.save(User.builder()
                .username("analyst").password(passwordEncoder.encode("analyst123"))
                .role(User.Role.ANALYST).build());

        userRepository.save(User.builder()
                .username("viewer").password(passwordEncoder.encode("viewer123"))
                .role(User.Role.VIEWER).build());

        recordRepository.save(FinancialRecord.builder()
                .description("Q1 Revenue").amount(new BigDecimal("50000.00"))
                .type(FinancialRecord.RecordType.INCOME)
                .date(LocalDate.now().minusMonths(2)).user(admin).build());

        recordRepository.save(FinancialRecord.builder()
                .description("Office Rent").amount(new BigDecimal("12000.00"))
                .type(FinancialRecord.RecordType.EXPENSE)
                .date(LocalDate.now().minusMonths(1)).user(analyst).build());

        recordRepository.save(FinancialRecord.builder()
                .description("Product Sales").amount(new BigDecimal("30000.00"))
                .type(FinancialRecord.RecordType.INCOME)
                .date(LocalDate.now()).user(analyst).build());

        System.out.println("Seed data loaded — admin / analyst / viewer (password = username + '123')");
    }
}