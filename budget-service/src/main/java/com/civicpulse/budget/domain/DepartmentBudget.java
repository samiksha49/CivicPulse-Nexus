package com.civicpulse.budget.domain;

import jakarta.persistence.*;
import java.math.BigDecimal;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity @Table(name = "department_budget")
@Getter @Setter @NoArgsConstructor
public class DepartmentBudget {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(nullable = false) private String department;
    @Column(name = "fiscal_year", nullable = false) private String fiscalYear;
    @Column(name = "allocated_amount", nullable = false, precision = 15, scale = 2) private BigDecimal allocatedAmount;
    @Column(name = "spent_amount", nullable = false, precision = 15, scale = 2) private BigDecimal spentAmount = BigDecimal.ZERO;
    @Version private Long version;
}
