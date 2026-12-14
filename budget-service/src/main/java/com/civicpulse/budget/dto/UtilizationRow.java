package com.civicpulse.budget.dto;

import java.math.BigDecimal;

public record UtilizationRow(Long budgetId, String department, BigDecimal allocated, BigDecimal spent,
    BigDecimal remaining, BigDecimal utilizationPercent, String status) {}
