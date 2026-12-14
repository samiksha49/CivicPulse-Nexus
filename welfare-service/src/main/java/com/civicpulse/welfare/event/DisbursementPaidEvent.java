package com.civicpulse.welfare.event;

import java.math.BigDecimal;
import java.time.Instant;

public record DisbursementPaidEvent(Long disbursementId, String reference, Long schemeId,
    String schemeCode, String department, String fiscalYear, Long beneficiaryId,
    Long citizenId, BigDecimal amount, Instant paidAt) {}
