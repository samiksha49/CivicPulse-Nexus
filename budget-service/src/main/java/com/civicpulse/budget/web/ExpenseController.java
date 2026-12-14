package com.civicpulse.budget.web;

import com.civicpulse.budget.domain.Expense;
import com.civicpulse.budget.dto.CategoryTotal;
import com.civicpulse.budget.service.BudgetService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController @RequestMapping("/api/budgets/{id}") @RequiredArgsConstructor
public class ExpenseController {
    private final BudgetService service;

    @GetMapping("/expenses") @PreAuthorize("hasAnyRole('ADMIN','COMMISSIONER','OFFICER')")
    public List<Expense> expenses(@PathVariable Long id) { return service.expensesOf(id); }

    @GetMapping("/categories") @PreAuthorize("hasAnyRole('ADMIN','COMMISSIONER','OFFICER')")
    public List<CategoryTotal> categories(@PathVariable Long id) { return service.categories(id); }
}
