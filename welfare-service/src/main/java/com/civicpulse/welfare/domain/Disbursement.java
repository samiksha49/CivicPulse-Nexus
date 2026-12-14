package com.civicpulse.welfare.domain;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity @Table(name = "disbursement")
@Getter @Setter @NoArgsConstructor
public class Disbursement {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(name = "beneficiary_id", nullable = false) private Long beneficiaryId;
    @Column(name = "scheme_id", nullable = false) private Long schemeId;
    @Column(nullable = false, precision = 12, scale = 2) private BigDecimal amount;
    @Column(name = "payment_period", nullable = false, length = 7) private String paymentPeriod;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 20) private DisbursementStatus status = DisbursementStatus.PENDING;
    @Column(length = 40) private String reference;
    @Column(name = "created_by", nullable = false, length = 80) private String createdBy;
    @Column(name = "approved_by", length = 80) private String approvedBy;
    @Column(name = "created_at", nullable = false) private Instant createdAt = Instant.now();
    @Column(name = "paid_at") private Instant paidAt;
}
