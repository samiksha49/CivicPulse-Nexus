package com.civicpulse.budget.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;

public record BudgetRequest(@NotBlank String department, @NotBlank String fiscalYear,
    @NotNull @Positive BigDecimal allocatedAmount) {}
