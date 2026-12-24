package it.unifi.ast.ui;

import java.math.BigDecimal;
import java.util.List;
import java.util.Locale;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import javax.swing.JOptionPane;
import javax.swing.BorderFactory;
import javax.swing.JScrollPane;
import javax.swing.border.EmptyBorder;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

import it.unifi.ast.model.Expense;

public class DashboardPanel extends JPanel implements DashboardView {

    private final JLabel totalExpensesAmountLabel;
    private final JLabel monthlyBudgetAmountLabel;
    private final JLabel remainingBalanceAmountLabel;

    private final DefaultTableModel recentExpensesTableModel;
    private final JTable recentExpensesTable;
    public DashboardPanel() {
        this.totalExpensesAmountLabel = new JLabel("€0.00");
        this.monthlyBudgetAmountLabel = new JLabel("€0.00");
        this.remainingBalanceAmountLabel = new JLabel("€0.00");

        this.recentExpensesTableModel = new DefaultTableModel(
                new Object[]{"Date", "Description", "Category", "Amount"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        this.recentExpensesTable = new JTable(recentExpensesTableModel);

        totalExpensesAmountLabel.setName("totalExpensesAmountLabel");
        monthlyBudgetAmountLabel.setName("monthlyBudgetAmountLabel");
        remainingBalanceAmountLabel.setName("remainingBalanceAmountLabel");
        recentExpensesTable.setName("recentExpensesTable");
        
        setLayout(new BorderLayout(15, 15));
        setBorder(new EmptyBorder(20, 20, 20, 20));

        JLabel dashboardTitleLabel = new JLabel("Dashboard Overview");
        dashboardTitleLabel.setName("dashboardTitleLabel");
        dashboardTitleLabel.setFont(
                new java.awt.Font("Tahoma", java.awt.Font.BOLD, 22));

        JPanel dashboardHeader = new JPanel(new BorderLayout(0, 15));
        dashboardHeader.add(dashboardTitleLabel, BorderLayout.NORTH);

        JPanel summaryPanel = new JPanel(new GridLayout(1, 3, 15, 0));

        summaryPanel.add(createSummaryCard("Total Expenses", totalExpensesAmountLabel));
        summaryPanel.add(createSummaryCard("Monthly Budget", monthlyBudgetAmountLabel));
        summaryPanel.add(createSummaryCard("Remaining Balance", remainingBalanceAmountLabel));

        JPanel recentExpensesPanel = new JPanel(new BorderLayout());
        recentExpensesPanel.setBorder(
                BorderFactory.createTitledBorder("Recent Expenses"));

        recentExpensesPanel.add(new JScrollPane(recentExpensesTable), BorderLayout.CENTER);

        dashboardHeader.add(summaryPanel, BorderLayout.CENTER);
        add(dashboardHeader, BorderLayout.NORTH);
        add(recentExpensesPanel, BorderLayout.CENTER);
    }
    private JPanel createSummaryCard(String title, JLabel amountLabel) {
        JPanel card = new JPanel(new BorderLayout(5, 10));

        JLabel titleLabel = new JLabel(title);

        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createEtchedBorder(),
                new EmptyBorder(15, 15, 15, 15)));

        card.add(titleLabel, BorderLayout.NORTH);
        card.add(amountLabel, BorderLayout.CENTER);

        return card;
    }
    @Override
    public void displayDashboard(
            BigDecimal totalExpenses,
            BigDecimal monthlyBudget,
            BigDecimal remainingBalance,
            List<Expense> recentExpenses) {

        totalExpensesAmountLabel.setText(
                String.format(Locale.US, "€%.2f", totalExpenses));

        monthlyBudgetAmountLabel.setText(
                String.format(Locale.US, "€%.2f", monthlyBudget));

        remainingBalanceAmountLabel.setText(
                String.format(Locale.US, "€%.2f", remainingBalance));

        recentExpensesTableModel.setRowCount(0);

        for (Expense expense : recentExpenses) {
            recentExpensesTableModel.addRow(new Object[]{
                    expense.getDate(),
                    expense.getDescription(),
                    expense.getCategory(),
                    String.format(Locale.US, "€%.2f", expense.getAmount())
            });
        }
    }
    @Override
    public void showError(String message) {
        JOptionPane.showMessageDialog(
                this,
                message,
                "Dashboard Error",
                JOptionPane.ERROR_MESSAGE);
    }
}