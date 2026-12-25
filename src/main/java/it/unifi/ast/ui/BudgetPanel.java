
package it.unifi.ast.ui;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

import it.unifi.ast.model.Budget;
import it.unifi.ast.model.Expense;

public class BudgetPanel extends JPanel implements BudgetView {

    private static final long serialVersionUID = 1L;

    private final List<Expense> expenses;
    private final List<Budget> budgets = new ArrayList<>();
    private JButton deleteBudgetButton;
    private Runnable deleteBudgetListener;
    private JTextField amountField;
    private JTextField monthField;
    private JComboBox<String> categoryComboBox;

    private JTable budgetsTable;
    private DefaultTableModel tableModel;

    private Runnable addBudgetListener;

    public BudgetPanel(List<Expense> expenses) {

        if (expenses == null) {
            throw new IllegalArgumentException(
                "Expenses cannot be null"
            );
        }

        this.expenses = expenses;

        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Screen title
        JLabel titleLabel = new JLabel("Manage Budgets");
        add(titleLabel, BorderLayout.NORTH);

        // Budget form
        JPanel formPanel = new JPanel(
            new GridLayout(4, 2, 10, 10)
        );

        amountField = new JTextField();
        amountField.setName("amountField");

        categoryComboBox = new JComboBox<>(new String[] {
            "Food",
            "Transport",
            "Shopping",
            "Bills",
            "Health",
            "Education",
            "Entertainment",
            "Other"
        });

        categoryComboBox.setName("categoryComboBox");

        monthField = new JTextField(YearMonth.now().toString());
        monthField.setName("monthField");

        JButton addBudgetButton = new JButton("Add Budget");
        addBudgetButton.setName("addBudgetButton");
        
        deleteBudgetButton = new JButton("Delete Budget");
        deleteBudgetButton.setName("deleteBudgetButton");

        formPanel.add(new JLabel("Budget Amount (€):"));
        formPanel.add(amountField);

        formPanel.add(new JLabel("Category:"));
        formPanel.add(categoryComboBox);

        formPanel.add(new JLabel("Month (yyyy-MM):"));
        formPanel.add(monthField);

        formPanel.add(addBudgetButton);
        formPanel.add(deleteBudgetButton);

        // Budget table
        tableModel = new DefaultTableModel(
            new String[] {
                "Month",
                "Category",
                "Budget Amount (€)",
                "Total Spent (€)",
                "Remaining (€)"
            }, 0
        ) {
            private static final long serialVersionUID = 1L;

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        budgetsTable = new JTable(tableModel);
        budgetsTable.setName("budgetsTable");

        JPanel centerPanel = new JPanel(
            new BorderLayout(10, 10)
        );

        centerPanel.add(formPanel, BorderLayout.NORTH);
        centerPanel.add(
            new JScrollPane(budgetsTable),
            BorderLayout.CENTER
        );

        add(centerPanel, BorderLayout.CENTER);

     // Delegate button action to the controller
        addBudgetButton.addActionListener(e -> {
            if (addBudgetListener != null) {
                addBudgetListener.run();
            }
        });

        deleteBudgetButton.addActionListener(e -> {
            if (deleteBudgetListener != null) {
                deleteBudgetListener.run();
            }
        });
    }

    @Override
    public String getAmount() {
        return amountField.getText().trim();
    }

    @Override
    public String getCategory() {
        return (String) categoryComboBox.getSelectedItem();
    }

    @Override
    public String getMonth() {
        return monthField.getText().trim();
    }

    @Override
    public void setAddBudgetListener(Runnable listener) {
        this.addBudgetListener = listener;
    }

    @Override
    public void setDeleteBudgetListener(Runnable listener) {
        this.deleteBudgetListener = listener;
    }
    
    @Override
    public void showAllBudgets(
            List<Budget> budgets,
            List<Expense> expenses) {

        this.budgets.clear();
        this.budgets.addAll(budgets);

        refreshBudgets(expenses);
    }

    @Override
    public void budgetAdded(
            Budget budget,
            List<Expense> expenses) {

        budgets.add(budget);

        refreshBudgets(expenses);
    }

    private void refreshBudgets(List<Expense> expenses) {

        tableModel.setRowCount(0);

        for (Budget budget : budgets) {

            BigDecimal spent = budget.calculateSpent(expenses);

            BigDecimal remaining =
                budget.calculateRemaining(expenses);

            tableModel.addRow(new Object[] {
                budget.getMonth(),
                budget.getCategory(),
                budget.getAmount(),
                spent,
                remaining
            });
        }
    }
    
    @Override
    public Long getSelectedBudgetId() {
        int selectedRow = budgetsTable.getSelectedRow();

        if (selectedRow == -1) {
            return null;
        }

        return budgets.get(
            budgetsTable.convertRowIndexToModel(selectedRow)
        ).getId();
    }

    @Override
    public void clearForm() {
        amountField.setText("");
    }

    @Override
    public void showSuccess(String message) {
        JOptionPane.showMessageDialog(this, message);
    }

    @Override
    public void showError(String message) {
        JOptionPane.showMessageDialog(
            this,
            message,
            "Budget Error",
            JOptionPane.ERROR_MESSAGE
        );
    }
    
    @Override
    public void budgetDeleted(Long budgetId, List<Expense> expenses) {
        budgets.removeIf(budget -> budgetId.equals(budget.getId()));
        refreshBudgets(expenses);
    }
    
    @Override
    public boolean confirmBudgetDeletion() {
        int result = JOptionPane.showConfirmDialog(
            this,
            "Are you sure you want to delete this budget?",
            "Confirm Budget Deletion",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE
        );

        return result == JOptionPane.YES_OPTION;
    }
}
