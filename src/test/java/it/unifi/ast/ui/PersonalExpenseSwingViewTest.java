
package it.unifi.ast.ui;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;
import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import static org.mockito.Mockito.clearInvocations;
import org.assertj.swing.core.BasicRobot;
import org.assertj.swing.core.Robot;
import org.assertj.swing.core.matcher.JLabelMatcher;
import org.assertj.swing.fixture.FrameFixture;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import javax.swing.SwingUtilities;
import it.unifi.ast.model.Budget;
import it.unifi.ast.model.Expense;
import it.unifi.ast.service.BudgetService;
import it.unifi.ast.service.ExpenseService;
import static org.mockito.Mockito.times;
import com.google.inject.AbstractModule;
import com.google.inject.Guice;
import com.google.inject.Injector;
import java.awt.AWTEvent;
import java.awt.EventQueue;
import java.awt.Toolkit;
import static org.assertj.core.api.Assertions.assertThatCode;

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
            expenses.add(new Expense(new BigDecimal(i * 10), "Expense " + i, currentMonth.atDay(i), "Food"));
        }

        List<Budget> budgets = List.of(new Budget(new BigDecimal("500.00"), "Food", currentMonth));

        when(expenseService.getAllExpenses()).thenReturn(expenses);
        when(budgetService.getAllBudgets()).thenReturn(budgets);

        PersonalExpenseSwingView frame = new PersonalExpenseSwingView(expenseService, budgetService);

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
        window.label(JLabelMatcher.withText("Dashboard Overview")).requireVisible();

        window.button("dashboardButton").requireVisible();
        window.button("expensesButton").requireVisible();
        window.button("budgetsButton").requireVisible();

        window.label("totalExpensesAmountLabel").requireVisible();
        window.label("monthlyBudgetAmountLabel").requireVisible();
        window.label("remainingBalanceAmountLabel").requireVisible();

        window.table("recentExpensesTable").requireVisible();
        assertThat(window.table("recentExpensesTable").rowCount()).isEqualTo(5);
    }

    @Test
    void shouldCalculateDashboardSummaryCorrectly() {
        assertThat(window.label("totalExpensesAmountLabel").text()).isEqualTo("€210.00");

        assertThat(window.label("monthlyBudgetAmountLabel").text()).isEqualTo("€500.00");

        assertThat(window.label("remainingBalanceAmountLabel").text()).isEqualTo("€290.00");
    }

    @Test
    void shouldDisplayFiveMostRecentExpenses() {
        String[][] contents = window.table("recentExpensesTable").contents();

        assertThat(contents.length).isEqualTo(5);

        assertThat(contents[0][1]).isEqualTo("Expense 6");
        assertThat(contents[4][1]).isEqualTo("Expense 2");
    }

    @Test
    void shouldNavigateBetweenApplicationScreens() {
        window.button("expensesButton").click();

        window.label(JLabelMatcher.withText("Manage Expenses")).requireVisible();

        window.button("budgetsButton").click();

        window.label(JLabelMatcher.withText("Manage Budgets")).requireVisible();

        window.button("dashboardButton").click();

        window.label(JLabelMatcher.withText("Dashboard Overview")).requireVisible();
        assertThat(window.label(JLabelMatcher.withText("Dashboard Overview")).target().isVisible()).isTrue();
    }

    @Test
    void shouldNavigateToBudgetsScreenWhenBudgetButtonIsClicked() {
        window.button("budgetsButton").click();
        robot.waitForIdle();

        window.label(JLabelMatcher.withText("Manage Budgets")).requireVisible();
        assertThat(window.label(JLabelMatcher.withText("Manage Budgets")).target().isVisible()).isTrue();
    }

    @Test
    void shouldSetCorrectApplicationTitle() {
        assertThat(window.target().getTitle()).isEqualTo("Personal Expense and Budget Management System");
    }

    @Test
    void shouldReloadDashboardWhenDashboardButtonIsClicked() {
        window.button("expensesButton").click();

        window.button("dashboardButton").click();

        verify(expenseService, org.mockito.Mockito.atLeast(2)).getAllExpenses();

        verify(budgetService, org.mockito.Mockito.atLeast(2)).getAllBudgets();
    }

    @Test
    void shouldReloadBudgetsWhenBudgetButtonIsClicked() throws Exception {
        clearInvocations(budgetService);

        SwingUtilities.invokeAndWait(() -> window.button("budgetsButton").target().doClick());

        verify(budgetService, times(1)).getAllBudgets();
    }

    @Test
    void shouldCreateWindowUsingGuiceInjector() {
        Injector injector = Guice.createInjector(new AbstractModule() {
            @Override
            protected void configure() {
                bind(ExpenseService.class).toInstance(expenseService);
                bind(BudgetService.class).toInstance(budgetService);
            }
        });

        PersonalExpenseSwingView frame = new PersonalExpenseSwingView(injector);

        assertThat(frame.getTitle()).isEqualTo("Personal Expense and Budget Management System");

        frame.dispose();
    }

    @Test
    void shouldLaunchApplicationUsingProvidedView() throws Exception {
        PersonalExpenseSwingView[] frame = new PersonalExpenseSwingView[1];

        SwingUtilities.invokeAndWait(() -> {
            PersonalExpenseSwingView.launchApplication(() -> {
                frame[0] = new PersonalExpenseSwingView(expenseService, budgetService);
                return frame[0];
            });

            assertThat(frame[0]).isNotNull();
            assertThat(frame[0].isVisible()).isTrue();

            frame[0].dispose();
        });
    }

    @Test
    void shouldHandleExceptionWhenLaunchingApplication() {
        assertThatCode(() -> PersonalExpenseSwingView.launchApplication(() -> {
            throw new RuntimeException("Test startup failure");
        })).doesNotThrowAnyException();
    }

    @Test
    void shouldCreateGuiceInjector() {
        Injector injector = PersonalExpenseSwingView.createInjector();

        assertThat(injector).isNotNull();
        assertThat(injector.getInstance(ExpenseService.class)).isNotNull();
        assertThat(injector.getInstance(BudgetService.class)).isNotNull();
    }

    @Test
    void shouldScheduleApplicationStartup() {
        Runnable[] scheduledTask = new Runnable[1];

        PersonalExpenseSwingView.scheduleStartup(task -> scheduledTask[0] = task, () -> null);

        assertThat(scheduledTask[0]).isNotNull();

        scheduledTask[0].run();
    }

    @Test
    void shouldCreateViewUsingDefaultConstructor() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            PersonalExpenseSwingView view = new PersonalExpenseSwingView();

            assertThat(view.getTitle()).isEqualTo("Personal Expense and Budget Management System");

            view.dispose();
        });
    }

    @Test
    void shouldScheduleStartupWhenMainIsCalled() {

        class CapturingEventQueue extends EventQueue {
            void restoreQueue() {
                pop();
            }

            @Override
            public void postEvent(AWTEvent event) {
                // Capture without executing the event.
            }
        }

        CapturingEventQueue capturingQueue = new CapturingEventQueue();

        Toolkit.getDefaultToolkit().getSystemEventQueue().push(capturingQueue);

        try {
            assertThatCode(() -> PersonalExpenseSwingView.main(new String[0])).doesNotThrowAnyException();
        } finally {
            capturingQueue.restoreQueue();
        }

    }
}