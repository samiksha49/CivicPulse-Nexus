package com.civicpulse.budget.dto;

import java.math.BigDecimal;

public record BudgetResponse(Long id, String department, String fiscalYear, BigDecimal allocatedAmount,
    BigDecimal spentAmount, BigDecimal remainingAmount, BigDecimal utilizationPercent) {}
