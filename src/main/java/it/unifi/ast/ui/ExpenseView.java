
package it.unifi.ast.ui;

import java.util.List;

import it.unifi.ast.model.Expense;

public interface ExpenseView {

    String getDescription();

    String getAmount();

    String getCategory();

    String getDate();

    void setAddExpenseListener(Runnable listener);

    void showAllExpenses(List<Expense> expenses);

    void expenseAdded(Expense expense);

    void clearForm();

    void showSuccess(String message);

    void showError(String message);
    
    void setDeleteExpenseListener(Runnable listener);

    Long getSelectedExpenseId();

    boolean confirmExpenseDeletion();

    void expenseDeleted(Long expenseId);
}
