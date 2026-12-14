package com.civicpulse.budget.domain;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity @Table(name = "expense")
@Getter @Setter @NoArgsConstructor
public class Expense {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(name = "budget_id", nullable = false) private Long budgetId;
    @Column(nullable = false, length = 40) private String category;
    @Column(nullable = false, precision = 12, scale = 2) private BigDecimal amount;
    @Column(length = 300) private String description;
    @Column(name = "source_type", nullable = false, length = 30) private String sourceType;
    @Column(name = "source_ref", nullable = false, unique = true, length = 60) private String sourceRef;
    @Column(name = "created_at") private Instant createdAt = Instant.now();
}
