package com.civicpulse.budget.service;

import com.civicpulse.budget.domain.*;
import com.civicpulse.budget.dto.*;
import com.civicpulse.budget.exception.*;
import com.civicpulse.budget.repository.*;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service @RequiredArgsConstructor @Slf4j
public class BudgetService {
    private final BudgetRepository budgets;
    private final ExpenseRepository expenses;
    private final AuditService audit;

    @Transactional
    public DepartmentBudget create(BudgetRequest request, String actor) {
        if (budgets.existsByDepartmentAndFiscalYear(request.department(), request.fiscalYear()))
            throw new BusinessRuleException("Budget already exists for this department and year");
        DepartmentBudget budget = new DepartmentBudget();
        budget.setDepartment(request.department()); budget.setFiscalYear(request.fiscalYear());
        budget.setAllocatedAmount(request.allocatedAmount());
        budgets.save(budget);
        audit.log(actor, "BUDGET_CREATED", "budget", budget.getId(), request.department() + " " + request.fiscalYear());
        return budget;
    }

    @Transactional
    public Expense addManualExpense(Long budgetId, ExpenseRequest request, String actor) {
        DepartmentBudget budget = budgets.findById(budgetId)
            .orElseThrow(() -> new NotFoundException("Budget " + budgetId + " not found"));
        if (budget.getSpentAmount().add(request.amount()).compareTo(budget.getAllocatedAmount()) > 0)
            throw new BusinessRuleException("Expense exceeds the remaining budget");
        String reference = "MAN-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        return save(budget, request.category(), request.amount(), request.description(), "MANUAL", reference, actor);
    }

    @Transactional
    public void recordDisbursement(String department, String fiscalYear, BigDecimal amount,
                                   String reference, String description) {
        if (expenses.existsBySourceRef(reference)) {
            log.info("Event {} already processed, skipping", reference);
            return;
        }
        DepartmentBudget budget = budgets.findByDepartmentAndFiscalYear(department, fiscalYear)
            .orElseThrow(() -> new NotFoundException("No budget for " + department + " " + fiscalYear));
        save(budget, "WELFARE_PAYOUT", amount, description, "DISBURSEMENT", reference, "kafka-consumer");
        if (utilization(budget).compareTo(BigDecimal.valueOf(95)) >= 0)
            log.warn("ALERT: {} budget is {}% utilized", department, utilization(budget));
    }

    private Expense save(DepartmentBudget budget, String category, BigDecimal amount, String description,
                         String sourceType, String sourceRef, String actor) {
        Expense expense = new Expense();
        expense.setBudgetId(budget.getId()); expense.setCategory(category); expense.setAmount(amount);
        expense.setDescription(description); expense.setSourceType(sourceType); expense.setSourceRef(sourceRef);
        expenses.save(expense);
        budget.setSpentAmount(budget.getSpentAmount().add(amount));
        audit.log(actor, "EXPENSE_RECORDED", "expense", expense.getId(), sourceRef + " " + amount);
        return expense;
    }

    @Transactional(readOnly = true)
    public UtilizationReport report(String fiscalYear) {
        List<UtilizationRow> rows = budgets.findByFiscalYearOrderByDepartment(fiscalYear).stream()
            .map(b -> new UtilizationRow(b.getId(), b.getDepartment(), b.getAllocatedAmount(), b.getSpentAmount(),
                b.getAllocatedAmount().subtract(b.getSpentAmount()), utilization(b), status(utilization(b))))
            .toList();
        BigDecimal allocated = rows.stream().map(UtilizationRow::allocated).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal spent = rows.stream().map(UtilizationRow::spent).reduce(BigDecimal.ZERO, BigDecimal::add);
        return new UtilizationReport(fiscalYear, allocated, spent, percent(spent, allocated), rows);
    }

    @Transactional(readOnly = true)
    public List<DepartmentBudget> list(String fiscalYear) { return budgets.findByFiscalYearOrderByDepartment(fiscalYear); }

    @Transactional(readOnly = true)
    public List<Expense> expensesOf(Long budgetId) {
        if (!budgets.existsById(budgetId)) throw new NotFoundException("Budget " + budgetId + " not found");
        return expenses.findByBudgetIdOrderByCreatedAtDesc(budgetId);
    }

    @Transactional(readOnly = true)
    public List<CategoryTotal> categories(Long budgetId) {
        if (!budgets.existsById(budgetId)) throw new NotFoundException("Budget " + budgetId + " not found");
        return expenses.totalsByCategory(budgetId);
    }

    private BigDecimal utilization(DepartmentBudget budget) { return percent(budget.getSpentAmount(), budget.getAllocatedAmount()); }
    private static BigDecimal percent(BigDecimal part, BigDecimal whole) {
        return whole.signum() == 0 ? BigDecimal.ZERO
            : part.multiply(BigDecimal.valueOf(100)).divide(whole, 1, RoundingMode.HALF_UP);
    }
    private static String status(BigDecimal percent) {
        if (percent.compareTo(BigDecimal.valueOf(95)) >= 0) return "CRITICAL";
        if (percent.compareTo(BigDecimal.valueOf(80)) >= 0) return "WATCH";
        return "HEALTHY";
    }
}
