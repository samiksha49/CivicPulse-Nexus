package com.civicpulse.welfare.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;

public record SchemeRequest(
    @NotBlank @Size(max = 30) String code,
    @NotBlank @Size(max = 150) String name,
    @NotBlank @Size(max = 80) String department,
    @Size(max = 500) String description,
    @NotNull @Positive BigDecimal allocatedBudget,
    @NotNull @Positive BigDecimal benefitAmount,
    @Min(0) int minAge,
    @Min(0) @Max(120) int maxAge,
    @NotNull @PositiveOrZero BigDecimal maxAnnualIncome,
    @NotNull LocalDate startDate,
    @NotNull LocalDate endDate
) {}
