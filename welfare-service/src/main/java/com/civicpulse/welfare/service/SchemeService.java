package com.civicpulse.welfare.service;

import com.civicpulse.welfare.domain.*;
import com.civicpulse.welfare.dto.*;
import com.civicpulse.welfare.exception.BusinessRuleException;
import com.civicpulse.welfare.exception.NotFoundException;
import com.civicpulse.welfare.repository.*;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class SchemeService {
    private final SchemeRepository schemes;
    private final BeneficiaryRepository beneficiaries;
    private final DisbursementRepository disbursements;
    private final AuditService audit;

    @Transactional
    public SchemeResponse create(SchemeRequest request, String actor) {
        if (schemes.existsByCode(request.code())) throw new BusinessRuleException("Scheme code already exists");
        if (request.endDate().isBefore(request.startDate())) throw new BusinessRuleException("End date before start date");
        if (request.minAge() > request.maxAge()) throw new BusinessRuleException("minAge greater than maxAge");
        WelfareScheme scheme = new WelfareScheme();
        scheme.setCode(request.code()); scheme.setName(request.name()); scheme.setDepartment(request.department());
        scheme.setDescription(request.description()); scheme.setAllocatedBudget(request.allocatedBudget());
        scheme.setBenefitAmount(request.benefitAmount()); scheme.setMinAge(request.minAge()); scheme.setMaxAge(request.maxAge());
        scheme.setMaxAnnualIncome(request.maxAnnualIncome()); scheme.setStartDate(request.startDate()); scheme.setEndDate(request.endDate());
        schemes.save(scheme);
        audit.log(actor, "SCHEME_CREATED", "scheme", scheme.getId(), scheme.getCode());
        return SchemeResponse.from(scheme);
    }

    @Transactional(readOnly = true)
    public List<SchemeResponse> list() { return schemes.findAll().stream().map(SchemeResponse::from).toList(); }

    @Transactional(readOnly = true)
    public WelfareScheme get(Long id) {
        return schemes.findById(id).orElseThrow(() -> new NotFoundException("Scheme " + id + " not found"));
    }

    @Transactional
    public SchemeResponse changeStatus(Long id, SchemeStatus target, String actor) {
        WelfareScheme scheme = get(id);
        if (scheme.getStatus() == SchemeStatus.CLOSED && target != SchemeStatus.CLOSED)
            throw new BusinessRuleException("A closed scheme cannot be reopened");
        scheme.setStatus(target);
        audit.log(actor, "SCHEME_" + target, "scheme", id, scheme.getCode());
        return SchemeResponse.from(scheme);
    }

    @Transactional(readOnly = true)
    public SchemeSummary summary(Long id) {
        WelfareScheme scheme = get(id);
        BigDecimal paid = disbursements.sumBySchemeAndStatus(id, DisbursementStatus.PAID);
        if (paid == null) paid = BigDecimal.ZERO;
        long count = beneficiaries.countBySchemeIdAndStatus(id, BeneficiaryStatus.ACTIVE);
        BigDecimal pct = scheme.getAllocatedBudget().signum() == 0 ? BigDecimal.ZERO
            : paid.multiply(BigDecimal.valueOf(100)).divide(scheme.getAllocatedBudget(), 1, RoundingMode.HALF_UP);
        return new SchemeSummary(id, scheme.getCode(), scheme.getName(), scheme.getDepartment(), count,
            scheme.getAllocatedBudget(), paid, pct);
    }
}
