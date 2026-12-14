package com.civicpulse.welfare.domain;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity @Table(name = "beneficiary")
@Getter @Setter @NoArgsConstructor
public class Beneficiary {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(name = "scheme_id", nullable = false) private Long schemeId;
    @Column(name = "citizen_id", nullable = false) private Long citizenId;
    @Column(name = "citizen_name", nullable = false, length = 120) private String citizenName;
    @Column(name = "declared_income", nullable = false, precision = 12, scale = 2) private BigDecimal declaredIncome;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 20) private BeneficiaryStatus status;
    @Column(name = "rejection_reason", length = 500) private String rejectionReason;
    @Column(name = "enrolled_at", nullable = false) private Instant enrolledAt = Instant.now();
}
