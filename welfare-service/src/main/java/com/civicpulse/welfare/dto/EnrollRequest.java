package com.civicpulse.welfare.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import java.math.BigDecimal;

public record EnrollRequest(@NotNull Long citizenId, @NotNull @PositiveOrZero BigDecimal declaredIncome) {}
