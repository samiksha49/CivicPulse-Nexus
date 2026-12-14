package com.civicpulse.welfare.service;

import com.civicpulse.welfare.domain.*;
import com.civicpulse.welfare.repository.DisbursementRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ComplianceService {
    private final DisbursementRepository disbursements;

    public List<String> validate(Beneficiary beneficiary, WelfareScheme scheme, String period) {
        List<String> violations = new ArrayList<>();
        LocalDate today = LocalDate.now();
        if (beneficiary.getStatus() != BeneficiaryStatus.ACTIVE)
            violations.add("Beneficiary is " + beneficiary.getStatus() + ", not ACTIVE");
        if (scheme.getStatus() != SchemeStatus.ACTIVE) violations.add("Scheme is " + scheme.getStatus());
        if (scheme.getStartDate() == null || scheme.getEndDate() == null
            || today.isBefore(scheme.getStartDate()) || today.isAfter(scheme.getEndDate()))
            violations.add("Scheme is outside its dates");
        YearMonth paymentMonth = YearMonth.parse(period);
        if (paymentMonth.isAfter(YearMonth.now())) violations.add("Payment period " + period + " is in the future");
        if (disbursements.existsByBeneficiaryIdAndPaymentPeriodAndStatusNot(
                beneficiary.getId(), period, DisbursementStatus.FAILED))
            violations.add("Beneficiary already has a payment for " + period);
        BigDecimal paid = disbursements.sumBySchemeAndStatus(scheme.getId(), DisbursementStatus.PAID);
        BigDecimal pending = disbursements.sumBySchemeAndStatus(scheme.getId(), DisbursementStatus.PENDING);
        BigDecimal used = (paid == null ? BigDecimal.ZERO : paid).add(pending == null ? BigDecimal.ZERO : pending);
        if (scheme.getAllocatedBudget().subtract(used).compareTo(scheme.getBenefitAmount()) < 0)
            violations.add("Scheme allocation exhausted");
        return violations;
    }
}
