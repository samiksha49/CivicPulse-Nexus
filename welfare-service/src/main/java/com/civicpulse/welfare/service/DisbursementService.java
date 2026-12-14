package com.civicpulse.welfare.service;

import com.civicpulse.welfare.domain.*;
import com.civicpulse.welfare.dto.*;
import com.civicpulse.welfare.event.*;
import com.civicpulse.welfare.exception.*;
import com.civicpulse.welfare.repository.*;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class DisbursementService {
    private final DisbursementRepository disbursements;
    private final BeneficiaryRepository beneficiaries;
    private final SchemeService schemes;
    private final ComplianceService compliance;
    private final DisbursementEventPublisher publisher;
    private final AuditService audit;

    @Transactional(readOnly = true)
    public ComplianceResult check(DisbursementRequest request) {
        var beneficiary = findBeneficiary(request.beneficiaryId());
        var violations = compliance.validate(beneficiary, schemes.get(beneficiary.getSchemeId()), request.paymentPeriod());
        return new ComplianceResult(violations.isEmpty(), violations);
    }

    @Transactional
    public Disbursement create(DisbursementRequest request, String officer) {
        var beneficiary = findBeneficiary(request.beneficiaryId());
        var scheme = schemes.get(beneficiary.getSchemeId());
        var violations = compliance.validate(beneficiary, scheme, request.paymentPeriod());
        if (!violations.isEmpty()) throw new BusinessRuleException("Compliance failed: " + String.join("; ", violations));
        var disbursement = new Disbursement();
        disbursement.setBeneficiaryId(beneficiary.getId()); disbursement.setSchemeId(scheme.getId());
        disbursement.setAmount(scheme.getBenefitAmount()); // Never trust a client-supplied payment amount.
        disbursement.setPaymentPeriod(request.paymentPeriod()); disbursement.setCreatedBy(officer);
        disbursements.save(disbursement);
        audit.log(officer, "DISBURSEMENT_CREATED", "disbursement", disbursement.getId(), disbursement.getAmount().toPlainString());
        return disbursement;
    }

    @Transactional
    public Disbursement approve(Long id, String commissioner) {
        var disbursement = disbursements.findById(id)
            .orElseThrow(() -> new NotFoundException("Disbursement " + id + " not found"));
        if (disbursement.getStatus() != DisbursementStatus.PENDING)
            throw new BusinessRuleException("Only PENDING payments can be approved");
        if (disbursement.getCreatedBy().equals(commissioner))
            throw new BusinessRuleException("Creator cannot approve own payment");
        disbursement.setStatus(DisbursementStatus.PAID);
        disbursement.setApprovedBy(commissioner);
        disbursement.setPaidAt(Instant.now());
        disbursement.setReference("DISB-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        var scheme = schemes.get(disbursement.getSchemeId());
        var beneficiary = findBeneficiary(disbursement.getBeneficiaryId());
        publisher.publishAfterCommit(new DisbursementPaidEvent(disbursement.getId(), disbursement.getReference(),
            scheme.getId(), scheme.getCode(), scheme.getDepartment(), fiscalYear(LocalDate.now()),
            beneficiary.getId(), beneficiary.getCitizenId(), disbursement.getAmount(), disbursement.getPaidAt()));
        audit.log(commissioner, "DISBURSEMENT_APPROVED", "disbursement", id, disbursement.getReference());
        return disbursement;
    }

    @Transactional(readOnly = true)
    public List<Disbursement> list(Long schemeId) { return disbursements.findBySchemeIdOrderByCreatedAtDesc(schemeId); }

    private Beneficiary findBeneficiary(Long id) {
        return beneficiaries.findById(id).orElseThrow(() -> new NotFoundException("Beneficiary " + id + " not found"));
    }

    static String fiscalYear(LocalDate date) {
        int start = date.getMonthValue() >= 4 ? date.getYear() : date.getYear() - 1;
        return start + "-" + String.valueOf(start + 1).substring(2);
    }
}
