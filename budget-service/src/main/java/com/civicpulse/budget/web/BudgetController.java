package com.civicpulse.budget.web;

import com.civicpulse.budget.domain.DepartmentBudget;
import com.civicpulse.budget.dto.*;
import com.civicpulse.budget.service.BudgetService;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController @RequestMapping("/api/budgets") @RequiredArgsConstructor
public class BudgetController {
    private final BudgetService service;

    @PostMapping @PreAuthorize("hasAnyRole('ADMIN','COMMISSIONER')") @ResponseStatus(HttpStatus.CREATED)
    public DepartmentBudget create(@Valid @RequestBody BudgetRequest request, Authentication auth) {
        return service.create(request, auth.getName());
    }

    @GetMapping @PreAuthorize("hasAnyRole('ADMIN','COMMISSIONER','OFFICER')")
    public List<DepartmentBudget> list(@RequestParam(defaultValue = "2026-27") String fiscalYear) {
        return service.list(fiscalYear);
    }

    @GetMapping("/report") @PreAuthorize("hasAnyRole('ADMIN','COMMISSIONER','OFFICER')")
    public UtilizationReport report(@RequestParam(defaultValue = "2026-27") String fiscalYear) {
        return service.report(fiscalYear);
    }

    @PostMapping("/{id}/expenses") @PreAuthorize("hasAnyRole('ADMIN','COMMISSIONER')") @ResponseStatus(HttpStatus.CREATED)
    public Object addExpense(@PathVariable Long id, @Valid @RequestBody ExpenseRequest request, Authentication auth) {
        return service.addManualExpense(id, request, auth.getName());
    }
}
