package com.civicpulse.welfare.domain;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "welfare_scheme")
@Getter @Setter @NoArgsConstructor
public class WelfareScheme {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(nullable = false, unique = true, length = 30) private String code;
    @Column(nullable = false, length = 150) private String name;
    @Column(nullable = false, length = 80) private String department;
    @Column(length = 500) private String description;
    @Column(name = "allocated_budget", nullable = false, precision = 15, scale = 2) private BigDecimal allocatedBudget;
    @Column(name = "benefit_amount", nullable = false, precision = 12, scale = 2) private BigDecimal benefitAmount;
    @Column(name = "min_age", nullable = false) private int minAge = 0;
    @Column(name = "max_age", nullable = false) private int maxAge = 120;
    @Column(name = "max_annual_income", nullable = false, precision = 12, scale = 2) private BigDecimal maxAnnualIncome;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 20) private SchemeStatus status = SchemeStatus.DRAFT;
    @Column(name = "start_date", nullable = false) private LocalDate startDate;
    @Column(name = "end_date", nullable = false) private LocalDate endDate;
}
