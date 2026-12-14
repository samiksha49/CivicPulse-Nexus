package com.civicpulse.welfare.service;

import com.civicpulse.welfare.domain.SchemeStatus;
import com.civicpulse.welfare.domain.WelfareScheme;
import com.civicpulse.welfare.dto.CitizenDto;
import com.civicpulse.welfare.dto.EligibilityResult;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.Period;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class EligibilityService {
    // Pure business rule function: the supplied date makes this easy to test.
    public EligibilityResult check(WelfareScheme scheme, CitizenDto citizen, BigDecimal declaredIncome, LocalDate today) {
        List<String> reasons = new ArrayList<>();
        if (scheme.getStatus() != SchemeStatus.ACTIVE) reasons.add("Scheme is not active");
        if (scheme.getStartDate() == null || scheme.getEndDate() == null
            || today.isBefore(scheme.getStartDate()) || today.isAfter(scheme.getEndDate())) {
            reasons.add("Scheme is outside its start/end dates");
        }
        if (citizen.dateOfBirth() == null) {
            reasons.add("Citizen date of birth missing");
        } else {
            int age = Period.between(citizen.dateOfBirth(), today).getYears();
            if (age < scheme.getMinAge() || age > scheme.getMaxAge())
                reasons.add("Age " + age + " not in range " + scheme.getMinAge() + "-" + scheme.getMaxAge());
        }
        if (declaredIncome.compareTo(scheme.getMaxAnnualIncome()) > 0)
            reasons.add("Income " + declaredIncome.stripTrailingZeros().toPlainString()
                + " is above limit " + scheme.getMaxAnnualIncome().stripTrailingZeros().toPlainString());
        return new EligibilityResult(reasons.isEmpty(), List.copyOf(reasons));
    }
}
