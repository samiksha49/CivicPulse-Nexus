package com.civicpulse.welfare.service;

import com.civicpulse.welfare.client.CitizenClient;
import com.civicpulse.welfare.domain.*;
import com.civicpulse.welfare.dto.*;
import com.civicpulse.welfare.exception.BusinessRuleException;
import com.civicpulse.welfare.exception.NotFoundException;
import com.civicpulse.welfare.repository.BeneficiaryRepository;
import java.time.LocalDate;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class BeneficiaryService {
    private final BeneficiaryRepository beneficiaries;
    private final SchemeService schemes;
    private final EligibilityService eligibility;
    private final CitizenClient citizens;
    private final AuditService audit;

    @Transactional(readOnly = true)
    public EligibilityResult checkOnly(Long schemeId, EnrollRequest request) {
        var scheme = schemes.get(schemeId);
        var citizen = citizens.getCitizen(request.citizenId());
        return eligibility.check(scheme, citizen, request.declaredIncome(), LocalDate.now());
    }

    @Transactional
    public Beneficiary enroll(Long schemeId, EnrollRequest request, String actor) {
        var scheme = schemes.get(schemeId);
        if (beneficiaries.existsBySchemeIdAndCitizenId(schemeId, request.citizenId()))
            throw new BusinessRuleException("Citizen already enrolled in this scheme");
        var citizen = citizens.getCitizen(request.citizenId());
        var result = eligibility.check(scheme, citizen, request.declaredIncome(), LocalDate.now());
        var beneficiary = new Beneficiary();
        beneficiary.setSchemeId(schemeId); beneficiary.setCitizenId(citizen.id());
        beneficiary.setCitizenName(citizen.fullName()); beneficiary.setDeclaredIncome(request.declaredIncome());
        beneficiary.setStatus(result.eligible() ? BeneficiaryStatus.ELIGIBLE : BeneficiaryStatus.REJECTED);
        beneficiary.setRejectionReason(result.eligible() ? null : String.join("; ", result.reasons()));
        beneficiaries.save(beneficiary);
        audit.log(actor, "BENEFICIARY_ENROLLED", "beneficiary", beneficiary.getId(), beneficiary.getStatus().name());
        return beneficiary;
    }

    @Transactional
    public Beneficiary changeStatus(Long id, BeneficiaryStatus target, String actor) {
        var beneficiary = beneficiaries.findById(id).orElseThrow(() -> new NotFoundException("Beneficiary " + id + " not found"));
        boolean allowed = (target == BeneficiaryStatus.ACTIVE &&
                (beneficiary.getStatus() == BeneficiaryStatus.ELIGIBLE || beneficiary.getStatus() == BeneficiaryStatus.SUSPENDED))
            || (target == BeneficiaryStatus.SUSPENDED && beneficiary.getStatus() == BeneficiaryStatus.ACTIVE);
        if (!allowed) throw new BusinessRuleException("Cannot move " + beneficiary.getStatus() + " to " + target);
        beneficiary.setStatus(target);
        audit.log(actor, "BENEFICIARY_" + target, "beneficiary", id, beneficiary.getCitizenName());
        return beneficiary;
    }

    @Transactional(readOnly = true)
    public Page<Beneficiary> search(Long schemeId, BeneficiaryStatus status, Pageable pageable) {
        return status == null ? beneficiaries.findBySchemeId(schemeId, pageable)
            : beneficiaries.findBySchemeIdAndStatus(schemeId, status, pageable);
    }
}
