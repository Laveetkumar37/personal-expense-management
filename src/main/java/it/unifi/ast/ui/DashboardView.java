package it.unifi.ast.ui;

import java.math.BigDecimal;
import java.util.List;

import it.unifi.ast.model.Expense;

public interface DashboardView {

    void displayDashboard(
            BigDecimal totalExpenses,
            BigDecimal monthlyBudget,
            BigDecimal remainingBalance,
            List<Expense> recentExpenses
    );

    void showError(String message);
}