
package it.unifi.ast.ui;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JFrame;

import org.assertj.swing.core.BasicRobot;
import org.assertj.swing.core.Robot;
import org.assertj.swing.core.matcher.JLabelMatcher;
import org.assertj.swing.fixture.FrameFixture;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import it.unifi.ast.model.Budget;
import it.unifi.ast.model.Expense;
import it.unifi.ast.service.BudgetService;
import it.unifi.ast.service.ExpenseService;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
class PersonalExpenseSwingViewTest {

    private Robot robot;
    private FrameFixture window;

    private ExpenseService expenseService;
    private BudgetService budgetService;

    @BeforeEach
    void setUp() {
        robot = BasicRobot.robotWithNewAwtHierarchy();

        expenseService = mock(ExpenseService.class);
        budgetService = mock(BudgetService.class);

        YearMonth currentMonth = YearMonth.now();

        List<Expense> expenses = new ArrayList<>();

        for (int i = 1; i <= 6; i++) {
            expenses.add(
                new Expense(
                    new BigDecimal(i * 10),
                    "Expense " + i,
                    currentMonth.atDay(i),
                    "Food"
                )
            );
        }

        List<Budget> budgets = List.of(
            new Budget(
                new BigDecimal("500.00"),
                "Food",
                currentMonth
            )
        );

        when(expenseService.getAllExpenses()).thenReturn(expenses);
        when(budgetService.getAllBudgets()).thenReturn(budgets);

        PersonalExpenseSwingView frame =
            new PersonalExpenseSwingView(expenseService, budgetService);

        window = new FrameFixture(robot, frame);
        window.show();
    }

    @AfterEach
    void tearDown() {
        if (window != null) {
            window.cleanUp();
        } else if (robot != null) {
            robot.cleanUp();
        }
    }

    @Test
    void shouldDisplayMainApplicationWindow() {
        window.label(JLabelMatcher.withText("Dashboard Overview"))
            .requireVisible();

        window.button("dashboardButton").requireVisible();
        window.button("expensesButton").requireVisible();
        window.button("budgetsButton").requireVisible();

        window.label("totalExpensesAmountLabel").requireVisible();
        window.label("monthlyBudgetAmountLabel").requireVisible();
        window.label("remainingBalanceAmountLabel").requireVisible();

        window.table("recentExpensesTable").requireVisible();
    }

    @Test
    void shouldCalculateDashboardSummaryCorrectly() {
        assertThat(window.label("totalExpensesAmountLabel").text())
            .isEqualTo("€210.00");

        assertThat(window.label("monthlyBudgetAmountLabel").text())
            .isEqualTo("€500.00");

        assertThat(window.label("remainingBalanceAmountLabel").text())
            .isEqualTo("€290.00");
    }

    @Test
    void shouldDisplayFiveMostRecentExpenses() {
        String[][] contents =
            window.table("recentExpensesTable").contents();

        assertThat(contents.length).isEqualTo(5);

        assertThat(contents[0][1]).isEqualTo("Expense 6");
        assertThat(contents[4][1]).isEqualTo("Expense 2");
    }

    @Test
    void shouldNavigateBetweenApplicationScreens() {
        window.button("expensesButton").click();

        window.label(JLabelMatcher.withText("Manage Expenses"))
            .requireVisible();

        window.button("budgetsButton").click();

        window.label(JLabelMatcher.withText("Manage Budgets"))
            .requireVisible();

        window.button("dashboardButton").click();

        window.label(JLabelMatcher.withText("Dashboard Overview"))
            .requireVisible();
    }
    @Test
    void shouldInitializeApplicationUsingDefaultConstructor() {
        PersonalExpenseSwingView frame = new PersonalExpenseSwingView();

        try {
            assertThat(frame).isNotNull();
            assertThat(frame.getTitle())
                .isEqualTo("Personal Expense and Budget Management System");
        } finally {
            frame.dispose();
        }
    }
    @Test
    void shouldLoadBudgetsWhenBudgetButtonIsClicked() {
        window.button("budgetsButton").click();

        verify(budgetService, times(2)).getAllBudgets();

        window.label(JLabelMatcher.withText("Manage Budgets"))
            .requireVisible();
    }
}
