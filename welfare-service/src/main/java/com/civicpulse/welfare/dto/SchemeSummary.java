package com.civicpulse.welfare.dto;

import java.math.BigDecimal;

public record SchemeSummary(Long id, String code, String name, String department,
    long beneficiaries, BigDecimal allocated, BigDecimal disbursed, BigDecimal utilizationPercent) {}
