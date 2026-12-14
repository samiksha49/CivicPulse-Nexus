package com.civicpulse.budget.dto;

import java.math.BigDecimal;
import java.util.List;

public record UtilizationReport(String fiscalYear, BigDecimal totalAllocated, BigDecimal totalSpent,
    BigDecimal overallPercent, List<UtilizationRow> rows) {}
