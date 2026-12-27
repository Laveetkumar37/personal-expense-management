
package it.unifi.ast.ui;

import java.util.List;

import it.unifi.ast.model.Budget;
import it.unifi.ast.model.Expense;

public interface BudgetView {

    String getAmount();

    String getCategory();

    String getMonth();

    void setAddBudgetListener(Runnable listener);

    void setDeleteBudgetListener(Runnable listener);

    void showAllBudgets(
            List<Budget> budgets,
            List<Expense> expenses
    );

    void budgetAdded(
            Budget budget,
            List<Expense> expenses
    );

    void clearForm();

    void showSuccess(String message);

    void showError(String message);
    
    void budgetDeleted(Long budgetId, List<Expense> expenses);
    
    Long getSelectedBudgetId();

    boolean confirmBudgetDeletion();
}
