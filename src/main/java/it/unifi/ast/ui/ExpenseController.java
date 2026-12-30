
package it.unifi.ast.ui;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import it.unifi.ast.model.Expense;
import it.unifi.ast.service.ExpenseService;

public class ExpenseController {

    private final ExpenseView view;
    private final ExpenseService expenseService;

    public ExpenseController(
            ExpenseView view,
            ExpenseService expenseService) {

        if (view == null || expenseService == null) {
            throw new IllegalArgumentException(
                "View and ExpenseService cannot be null"
            );
        }

        this.view = view;
        this.expenseService = expenseService;

        this.view.setAddExpenseListener(this::addExpense);
        this.view.setDeleteExpenseListener(this::deleteExpense);
//        loadExpenses();
    }

    public void addExpense() {
        try {
            String description = view.getDescription();
            BigDecimal amount = new BigDecimal(view.getAmount());
            String category = view.getCategory();
            LocalDate date = LocalDate.parse(view.getDate());

            Expense expense = new Expense(
                amount,
                description,
                date,
                category
            );

            Expense savedExpense =
                expenseService.addExpense(expense);

            view.expenseAdded(savedExpense);
            view.clearForm();
            view.showSuccess("Expense added successfully!");

        } catch (RuntimeException e) {
            view.showError(e.getMessage());
        }
    }

    public void loadExpenses() {
        try {
            List<Expense> expenses =
                expenseService.getAllExpenses();

            view.showAllExpenses(expenses);

        } catch (RuntimeException e) {
            view.showError(e.getMessage());
        }
    }
    
    public void deleteExpense() {
        try {
            Long expenseId = view.getSelectedExpenseId();

            if (expenseId == null) {
                view.showError("Please select an expense to delete.");
                return;
            }

            boolean confirmed = view.confirmExpenseDeletion();

            if (!confirmed) {
                return;
            }

            boolean deleted = expenseService.deleteExpense(expenseId);

            if (!deleted) {
                view.showError("Could not delete expense.");
                return;
            }

            view.expenseDeleted(expenseId);
            view.showSuccess("Expense deleted successfully!");

        } catch (RuntimeException e) {
            view.showError("Could not delete expense: " + e.getMessage());
        }
    }
}
