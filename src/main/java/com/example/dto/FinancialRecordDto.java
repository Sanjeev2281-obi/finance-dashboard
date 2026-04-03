package com.example.dto;

import com.example.entity.FinancialRecord.RecordType;
import jakarta.validation.constraints.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;

public class FinancialRecordDto {

    @Data
    public static class Request {

        @NotBlank(message = "Description is required")
        @Size(max = 255, message = "Description must be 255 characters or fewer")
        private String description;

        @NotNull(message = "Amount is required")
        @Positive(message = "Amount must be positive")
        @Digits(integer = 12, fraction = 2, message = "Invalid amount format")
        private BigDecimal amount;

        @NotNull(message = "Type is required (INCOME or EXPENSE)")
        private RecordType type;

        @NotNull(message = "Date is required")
        @PastOrPresent(message = "Date cannot be in the future")
        private LocalDate date;
    }

    @Data
    public static class Response {
        private Long id;
        private String description;
        private BigDecimal amount;
        private RecordType type;
        private LocalDate date;
        private String username;
    }
}