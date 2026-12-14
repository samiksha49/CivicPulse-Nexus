package com.civicpulse.budget.repository;

import com.civicpulse.budget.domain.Expense;
import com.civicpulse.budget.dto.CategoryTotal;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ExpenseRepository extends JpaRepository<Expense, Long> {
    boolean existsBySourceRef(String sourceRef);
    List<Expense> findByBudgetIdOrderByCreatedAtDesc(Long budgetId);
    @Query("select new com.civicpulse.budget.dto.CategoryTotal(e.category, sum(e.amount)) from Expense e where e.budgetId = :budgetId group by e.category")
    List<CategoryTotal> totalsByCategory(@Param("budgetId") Long budgetId);
}
