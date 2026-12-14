package com.civicpulse.welfare.repository;

import com.civicpulse.welfare.domain.Beneficiary;
import com.civicpulse.welfare.domain.BeneficiaryStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BeneficiaryRepository extends JpaRepository<Beneficiary, Long> {
    boolean existsBySchemeIdAndCitizenId(Long schemeId, Long citizenId);
    Page<Beneficiary> findBySchemeId(Long schemeId, Pageable pageable);
    Page<Beneficiary> findBySchemeIdAndStatus(Long schemeId, BeneficiaryStatus status, Pageable pageable);
    long countBySchemeIdAndStatus(Long schemeId, BeneficiaryStatus status);
}
