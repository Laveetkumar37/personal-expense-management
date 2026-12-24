
package it.unifi.ast.ui;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.List;

import it.unifi.ast.model.Budget;
import it.unifi.ast.model.Expense;
import it.unifi.ast.service.BudgetService;

public class BudgetController {

    private final BudgetView view;
    private final BudgetService budgetService;
    private final List<Expense> expenses;

    public BudgetController(
            BudgetView view,
            BudgetService budgetService,
            List<Expense> expenses) {

        if (view == null || budgetService == null || expenses == null) {
            throw new IllegalArgumentException(
                "View, BudgetService and expenses cannot be null"
            );
        }

        this.view = view;
        this.budgetService = budgetService;
        this.expenses = expenses;

        this.view.setAddBudgetListener(this::addBudget);

        loadBudgets();
    }

    public void addBudget() {
        try {
            BigDecimal amount = new BigDecimal(view.getAmount());
            String category = view.getCategory();
            YearMonth month = YearMonth.parse(view.getMonth());

            Budget budget = new Budget(
                amount,
                category,
                month
            );

            budgetService.addBudget(budget);

            view.budgetAdded(budget, expenses);
            view.clearForm();
            view.showSuccess("Budget added successfully!");

        } catch (RuntimeException e) {
            view.showError(e.getMessage());
        }
    }

    public void loadBudgets() {
        try {
            List<Budget> budgets = budgetService.getAllBudgets();

            view.showAllBudgets(budgets, expenses);

        } catch (RuntimeException e) {
            view.showError("Could not load budgets: " + e.getMessage());
        }
    }
}
