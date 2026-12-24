
package it.unifi.ast.ui;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.EventQueue;
import java.awt.Font;
import java.awt.GridLayout;
import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JButton;
import javax.swing.SwingConstants;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableModel;

import java.awt.Color;

import it.unifi.ast.model.Budget;
import it.unifi.ast.model.Expense;
import it.unifi.ast.service.ExpenseService;
import it.unifi.ast.service.BudgetService;
import com.google.inject.Guice;
import com.google.inject.Injector;

import it.unifi.ast.config.AppModule;
public class PersonalExpenseSwingView extends JFrame {

    private static final long serialVersionUID = 1L;

    private ExpenseService expenseService;
    private BudgetService budgetService;

    private JLabel totalExpensesAmountLabel;
    private JLabel monthlyBudgetAmountLabel;
    private JLabel remainingBalanceAmountLabel;

    private DefaultTableModel recentExpensesTableModel;

    public static void main(String[] args) {
        EventQueue.invokeLater(() -> {
            try {
                PersonalExpenseSwingView frame =
                        new PersonalExpenseSwingView();

                frame.setVisible(true);

            } catch (Exception e) {
                e.printStackTrace();
            }
        });
    }

    public PersonalExpenseSwingView() {
        this(Guice.createInjector(new AppModule()));
    }

    private PersonalExpenseSwingView(Injector injector) {
        this(
            injector.getInstance(ExpenseService.class),
            injector.getInstance(BudgetService.class)
        );
    }

    PersonalExpenseSwingView(
            ExpenseService expenseService,
            BudgetService budgetService) {

        this.expenseService = expenseService;
        this.budgetService = budgetService;

        setTitle("Personal Expense and Budget Management System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 600);
        setLocationRelativeTo(null);
        setResizable(false);

        // Header
        JPanel header = new JPanel();
        getContentPane().add(header, BorderLayout.NORTH);

        JLabel applicationTitle = new JLabel(
                "Personal Expense and Budget Management System");

        applicationTitle.setVerticalAlignment(SwingConstants.TOP);
        applicationTitle.setHorizontalAlignment(SwingConstants.CENTER);
        applicationTitle.setFont(
                new Font("SansSerif", Font.BOLD, 20));

        header.add(applicationTitle);

        // Navigation
        JPanel navigationPanel = new JPanel();
        getContentPane().add(navigationPanel, BorderLayout.WEST);
        navigationPanel.setLayout(new GridLayout(3, 1, 0, 5));

        JButton dashboardButton = new JButton("Dashboard");
        dashboardButton.setName("dashboardButton");

        JButton expensesButton = new JButton("Expenses");
        expensesButton.setName("expensesButton");

        JButton budgetsButton = new JButton("Budgets");
        budgetsButton.setName("budgetsButton");

        navigationPanel.add(dashboardButton);
        navigationPanel.add(expensesButton);
        navigationPanel.add(budgetsButton);

        // Main content with CardLayout
        CardLayout cardLayout = new CardLayout();
        JPanel mainContentPanel = new JPanel(cardLayout);

        getContentPane().add(mainContentPanel, BorderLayout.CENTER);

        // Dashboard
        JPanel dashboardPanel =
                new JPanel(new BorderLayout(0, 0));

        JLabel dashboardTitleLabel =
                new JLabel("Dashboard Overview");
        dashboardTitleLabel.setName("dashboardTitleLabel");
        dashboardTitleLabel.setFont(
                new Font("Tahoma", Font.BOLD, 22));
        dashboardPanel.add(
                dashboardTitleLabel, BorderLayout.NORTH);

        // Summary cards
        JPanel summaryPanel = new JPanel();
        summaryPanel.setLayout(new GridLayout(1, 3, 10, 10));

        dashboardPanel.add(summaryPanel, BorderLayout.CENTER);

        // Total Expenses card
        JPanel totalExpensesPanel = new JPanel();
        totalExpensesPanel.setBorder(
                new LineBorder(Color.LIGHT_GRAY));

        totalExpensesPanel.setLayout(
                new BorderLayout(0, 0));

        JLabel totalExpensesTitleLabel =
                new JLabel("Total Expenses");

        totalExpensesTitleLabel.setHorizontalAlignment(
                SwingConstants.CENTER);

        totalExpensesTitleLabel.setFont(
                new Font("Tahoma", Font.BOLD, 16));

        totalExpensesPanel.add(
                totalExpensesTitleLabel, BorderLayout.NORTH);

        totalExpensesAmountLabel = new JLabel("€0.00");
        totalExpensesAmountLabel.setName("totalExpensesAmountLabel");

        totalExpensesAmountLabel.setHorizontalAlignment(
                SwingConstants.CENTER);

        totalExpensesAmountLabel.setFont(
                new Font("Tahoma", Font.BOLD, 22));

        totalExpensesPanel.add(
                totalExpensesAmountLabel, BorderLayout.CENTER);

        summaryPanel.add(totalExpensesPanel);

        // Monthly Budget card
        JPanel monthlyBudgetPanel = new JPanel();

        monthlyBudgetPanel.setBorder(
                new LineBorder(Color.LIGHT_GRAY));

        monthlyBudgetPanel.setLayout(
                new BorderLayout(0, 0));

        JLabel monthlyBudgetTitleLabel =
                new JLabel("Monthly Budget");

        monthlyBudgetTitleLabel.setHorizontalAlignment(
                SwingConstants.CENTER);

        monthlyBudgetTitleLabel.setFont(
                new Font("Tahoma", Font.BOLD, 16));

        monthlyBudgetPanel.add(
                monthlyBudgetTitleLabel, BorderLayout.NORTH);

        monthlyBudgetAmountLabel = new JLabel("€0.00");
        monthlyBudgetAmountLabel.setName("monthlyBudgetAmountLabel");

        monthlyBudgetAmountLabel.setHorizontalAlignment(
                SwingConstants.CENTER);

        monthlyBudgetAmountLabel.setFont(
                new Font("Tahoma", Font.BOLD, 22));

        monthlyBudgetPanel.add(
                monthlyBudgetAmountLabel, BorderLayout.CENTER);

        summaryPanel.add(monthlyBudgetPanel);

        // Remaining Balance card
        JPanel remainingBalancePanel = new JPanel();

        remainingBalancePanel.setBorder(
                new LineBorder(Color.LIGHT_GRAY));

        remainingBalancePanel.setLayout(
                new BorderLayout(0, 0));

        JLabel remainingBalanceTitleLabel =
                new JLabel("Remaining Balance");

        remainingBalanceTitleLabel.setHorizontalAlignment(
                SwingConstants.CENTER);

        remainingBalanceTitleLabel.setFont(
                new Font("Tahoma", Font.BOLD, 16));

        remainingBalancePanel.add(
                remainingBalanceTitleLabel, BorderLayout.NORTH);

        remainingBalanceAmountLabel = new JLabel("€0.00");
        remainingBalanceAmountLabel.setName("remainingBalanceAmountLabel");

        remainingBalanceAmountLabel.setHorizontalAlignment(
                SwingConstants.CENTER);

        remainingBalanceAmountLabel.setFont(
                new Font("Tahoma", Font.BOLD, 22));

        remainingBalancePanel.add(
                remainingBalanceAmountLabel, BorderLayout.CENTER);

        summaryPanel.add(remainingBalancePanel);

        // Recent Expenses
        JPanel recentExpensesPanel = new JPanel();
        recentExpensesPanel.setLayout(
                new BorderLayout(0, 0));

        dashboardPanel.add(
                recentExpensesPanel, BorderLayout.SOUTH);

        JLabel recentExpensesTitleLabel =
                new JLabel("Recent Expenses");

        recentExpensesTitleLabel.setFont(
                new Font("Tahoma", Font.BOLD, 16));

        recentExpensesPanel.add(
                recentExpensesTitleLabel, BorderLayout.NORTH);

        recentExpensesTableModel = new DefaultTableModel(
                new Object[][] {},
                new String[] {
                        "Date",
                        "Description",
                        "Category",
                        "Amount"
                }) {

            private static final long serialVersionUID = 1L;

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        JTable recentExpensesTable =
                new JTable(recentExpensesTableModel);

        recentExpensesTable.setName("recentExpensesTable");

        JScrollPane scrollPane =
                new JScrollPane(recentExpensesTable);

        recentExpensesPanel.add(
                scrollPane, BorderLayout.CENTER);

        // Shared expense list
        List<Expense> sharedExpenses = new ArrayList<>();

        // Register screens
        mainContentPanel.add(
                dashboardPanel, "DASHBOARD");

        ExpensesPanel expensesPanel = new ExpensesPanel(sharedExpenses);

        new ExpenseController(expensesPanel, expenseService);

        mainContentPanel.add(
            expensesPanel,
            "EXPENSES");

        BudgetPanel budgetPanel =
                new BudgetPanel(sharedExpenses);

        BudgetController budgetController =
                new BudgetController(
                        budgetPanel,
                        budgetService,
                        sharedExpenses
                );

        mainContentPanel.add(
                budgetPanel, "BUDGETS");

        // Navigation actions
        dashboardButton.addActionListener(e -> {
            refreshDashboard();
            cardLayout.show(mainContentPanel, "DASHBOARD");
        });

        expensesButton.addActionListener(e ->
                cardLayout.show(mainContentPanel, "EXPENSES"));

        budgetsButton.addActionListener(e -> {
            budgetController.loadBudgets();
            cardLayout.show(mainContentPanel, "BUDGETS");
        });

        // Load Dashboard initially
        refreshDashboard();

        cardLayout.show(mainContentPanel, "DASHBOARD");
    }

    // Refresh Dashboard using existing services
    private void refreshDashboard() {

        try {

            List<Expense> expenses =
                    expenseService.getAllExpenses();

            List<Budget> budgets =
                    budgetService.getAllBudgets();

            BigDecimal totalExpenses = BigDecimal.ZERO;
            BigDecimal monthlyBudget = BigDecimal.ZERO;
            BigDecimal remainingBalance = BigDecimal.ZERO;

            YearMonth currentMonth = YearMonth.now();

            // Calculate total expenses
            for (Expense expense : expenses) {
                totalExpenses = totalExpenses.add(
                        expense.getAmount());
            }

            // Calculate current month's budget
            for (Budget budget : budgets) {

                if (budget.getMonth().equals(currentMonth)) {

                    monthlyBudget = monthlyBudget.add(
                            budget.getAmount());

                    remainingBalance = remainingBalance.add(
                            budget.calculateRemaining(expenses));
                }
            }

            // Update summary cards
            totalExpensesAmountLabel.setText(
                    formatCurrency(totalExpenses));

            monthlyBudgetAmountLabel.setText(
                    formatCurrency(monthlyBudget));

            remainingBalanceAmountLabel.setText(
                    formatCurrency(remainingBalance));

            // Display latest five expenses
            recentExpensesTableModel.setRowCount(0);

            List<Expense> recentExpenses =
                    new ArrayList<>(expenses);

            recentExpenses.sort(
                    Comparator.comparing(Expense::getDate)
                            .reversed());

            int limit = Math.min(5, recentExpenses.size());

            for (int i = 0; i < limit; i++) {

                Expense expense = recentExpenses.get(i);

                recentExpensesTableModel.addRow(
                        new Object[] {
                                expense.getDate(),
                                expense.getDescription(),
                                expense.getCategory(),
                                formatCurrency(expense.getAmount())
                        });
            }

        } catch (Exception e) {

            e.printStackTrace();

            javax.swing.JOptionPane.showMessageDialog(
                    this,
                    "Unable to load Dashboard data: "
                            + e.getMessage(),
                    "Dashboard Error",
                    javax.swing.JOptionPane.ERROR_MESSAGE);
        }
    }

    private String formatCurrency(BigDecimal amount) {
        return String.format(
                Locale.US, "€%.2f", amount);
    }
}
