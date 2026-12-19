package com.civicpulse.reporting.dto;
import java.math.BigDecimal;
public record DepartmentPerformance(String department,long resolved,BigDecimal slaPercent,BigDecimal averageHours) {}
