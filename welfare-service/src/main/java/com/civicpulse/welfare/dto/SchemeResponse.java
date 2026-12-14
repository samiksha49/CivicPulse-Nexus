package com.civicpulse.welfare.dto;

import com.civicpulse.welfare.domain.SchemeStatus;
import com.civicpulse.welfare.domain.WelfareScheme;
import java.math.BigDecimal;
import java.time.LocalDate;

public record SchemeResponse(Long id, String code, String name, String department,
    BigDecimal allocatedBudget, BigDecimal benefitAmount, int minAge, int maxAge,
    BigDecimal maxAnnualIncome, SchemeStatus status, LocalDate startDate, LocalDate endDate) {
    public static SchemeResponse from(WelfareScheme s) {
        return new SchemeResponse(s.getId(), s.getCode(), s.getName(), s.getDepartment(),
            s.getAllocatedBudget(), s.getBenefitAmount(), s.getMinAge(), s.getMaxAge(),
            s.getMaxAnnualIncome(), s.getStatus(), s.getStartDate(), s.getEndDate());
    }
}
