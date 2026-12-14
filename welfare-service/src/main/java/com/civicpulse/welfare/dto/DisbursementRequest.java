package com.civicpulse.welfare.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

public record DisbursementRequest(
    @NotNull Long beneficiaryId,
    @NotBlank @Pattern(regexp = "\\d{4}-(0[1-9]|1[0-2])") String paymentPeriod
) {}
