
package it.unifi.ast.ui;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.EventQueue;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JButton;
import javax.swing.SwingConstants;
import it.unifi.ast.model.Expense;
import it.unifi.ast.service.ExpenseService;
import it.unifi.ast.service.BudgetService;
import com.google.inject.Guice;
import com.google.inject.Injector;
import it.unifi.ast.config.AppModule;
import java.util.function.Supplier;
import java.util.function.Consumer;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

public class PersonalExpenseSwingView extends JFrame {

    private static final long serialVersionUID = 1L;

    private ExpenseService expenseService;
    private BudgetService budgetService;

    public static void main(String[] args) {
        scheduleStartup(
                EventQueue::invokeLater,
                PersonalExpenseSwingView::new
        );
    }

    static void scheduleStartup(
            Consumer<Runnable> scheduler,
            Supplier<PersonalExpenseSwingView> viewSupplier) {

        scheduler.accept(() -> launchApplication(viewSupplier));
    }

    static void launchApplication(Supplier<PersonalExpenseSwingView> viewSupplier) {
        try {
            PersonalExpenseSwingView frame = viewSupplier.get();
            frame.setVisible(true);
        } catch (Exception e) {
            System.err.println("Application startup failed: " + e.getMessage());
        }
    }

    public PersonalExpenseSwingView() {
        this(createInjector());
    }

    static Injector createInjector() {
        return Guice.createInjector(new AppModule());
    }

    PersonalExpenseSwingView(Injector injector) {
        this(injector.getInstance(ExpenseService.class), injector.getInstance(BudgetService.class));
    }

    PersonalExpenseSwingView(ExpenseService expenseService, BudgetService budgetService) {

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

        JLabel applicationTitle = new JLabel("Personal Expense and Budget Management System");

        applicationTitle.setVerticalAlignment(SwingConstants.TOP);
        applicationTitle.setHorizontalAlignment(SwingConstants.CENTER);
        applicationTitle.setFont(new Font("SansSerif", Font.BOLD, 20));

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

        // Dashboard MVC
        DashboardPanel dashboardPanel = new DashboardPanel();

        DashboardController dashboardController = new DashboardController(dashboardPanel, expenseService,
                budgetService);

        mainContentPanel.add(dashboardPanel, "DASHBOARD");

        // Shared expense list
        List<Expense> sharedExpenses = new ArrayList<>();

        ExpensesPanel expensesPanel = new ExpensesPanel(sharedExpenses);

        ExpenseController expenseController =
                new ExpenseController(expensesPanel, expenseService);

        mainContentPanel.add(expensesPanel, "EXPENSES");

        BudgetPanel budgetPanel = new BudgetPanel(sharedExpenses);

        BudgetController budgetController = new BudgetController(budgetPanel, budgetService, sharedExpenses);

        mainContentPanel.add(budgetPanel, "BUDGETS");

        // Navigation actions
        dashboardButton.addActionListener(e -> {
            dashboardController.loadDashboard();
            cardLayout.show(mainContentPanel, "DASHBOARD");
        });

        expensesButton.addActionListener(e -> cardLayout.show(mainContentPanel, "EXPENSES"));

        budgetsButton.addActionListener(e -> {
            budgetController.loadBudgets();
            cardLayout.show(mainContentPanel, "BUDGETS");
        });

     // Load Dashboard when the window opens
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowOpened(WindowEvent e) {
                dashboardController.loadDashboard();
                expenseController.loadExpenses();
                budgetController.loadBudgets();
            }
        });

        cardLayout.show(mainContentPanel, "DASHBOARD");
    }

}