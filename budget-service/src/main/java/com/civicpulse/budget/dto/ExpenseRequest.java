package com.civicpulse.budget.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;

public record ExpenseRequest(@NotBlank String category, @NotNull @Positive BigDecimal amount, String description) {}
