package com.civicpulse.welfare.repository;

import com.civicpulse.welfare.domain.Disbursement;
import com.civicpulse.welfare.domain.DisbursementStatus;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface DisbursementRepository extends JpaRepository<Disbursement, Long> {
    boolean existsByBeneficiaryIdAndPaymentPeriodAndStatusNot(Long beneficiaryId, String period, DisbursementStatus status);
    List<Disbursement> findBySchemeIdOrderByCreatedAtDesc(Long schemeId);

    @Query("select coalesce(sum(d.amount), 0) from Disbursement d where d.schemeId = :schemeId and d.status = :status")
    BigDecimal sumBySchemeAndStatus(@Param("schemeId") Long schemeId, @Param("status") DisbursementStatus status);
}
