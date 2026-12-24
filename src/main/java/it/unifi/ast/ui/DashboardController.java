package it.unifi.ast.ui;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import it.unifi.ast.model.Budget;
import it.unifi.ast.model.Expense;
import it.unifi.ast.service.BudgetService;
import it.unifi.ast.service.ExpenseService;

public class DashboardController {

    private static final int MAX_RECENT_EXPENSES = 5;

    private final DashboardView view;
    private final ExpenseService expenseService;
    private final BudgetService budgetService;


public DashboardController(
        DashboardView view,
        ExpenseService expenseService,
        BudgetService budgetService) {

    if (view == null || expenseService == null || budgetService == null) {
        throw new IllegalArgumentException(
                "View and services cannot be null");
    }

    this.view = view;
    this.expenseService = expenseService;
    this.budgetService = budgetService;
	}

public void loadDashboard() {
    try {
        List<Expense> expenses = expenseService.getAllExpenses();
        List<Budget> budgets = budgetService.getAllBudgets();

        BigDecimal totalExpenses = expenses.stream()
                .map(Expense::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        YearMonth currentMonth = YearMonth.now();

        List<Budget> currentMonthBudgets = budgets.stream()
                .filter(budget -> budget.getMonth().equals(currentMonth))
                .toList();

        BigDecimal monthlyBudget = currentMonthBudgets.stream()
                .map(Budget::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal remainingBalance = currentMonthBudgets.stream()
                .map(budget -> budget.calculateRemaining(expenses))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        List<Expense> recentExpenses = new ArrayList<>(expenses);

        recentExpenses.sort(
                Comparator.comparing(Expense::getDate).reversed());

        if (recentExpenses.size() > MAX_RECENT_EXPENSES) {
            recentExpenses = recentExpenses.subList(0, MAX_RECENT_EXPENSES);
        }

        view.displayDashboard(
                totalExpenses,
                monthlyBudget,
                remainingBalance,
                recentExpenses);

    } catch (RuntimeException e) {
        view.showError(e.getMessage());
    }
}
}