package com.civicpulse.reporting.dto;
import java.math.BigDecimal;
public record KpiSummary(BigDecimal citizenSatisfaction,BigDecimal slaCompliancePercent,
 BigDecimal revenueCollected,BigDecimal welfareDisbursed,long grievancesFiled,long grievancesResolved,
 long grievancesEscalated,BigDecimal resolutionRatePercent,BigDecimal averageResolutionHours,
 long applicationsSubmitted,long certificatesIssued) {}
