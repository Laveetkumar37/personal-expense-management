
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

class BudgetPanelTest {

    private Robot robot;
    private FrameFixture window;
    private BudgetService budgetService;

    @BeforeEach
    void setUp() {
        robot = BasicRobot.robotWithNewAwtHierarchy();

        budgetService = mock(BudgetService.class);

        List<Budget> savedBudgets = List.of(
            new Budget(
                new BigDecimal("100.00"),
                "Food",
                YearMonth.of(2026, 12)
            )
        );

        when(budgetService.getAllBudgets())
            .thenReturn(savedBudgets);

        List<Expense> expenses = new ArrayList<>();

        expenses.add(
            new Expense(
                new BigDecimal("25.50"),
                "Lunch",
                LocalDate.of(2026, 12, 10),
                "Food"
            )
        );

        // Create the View
        BudgetPanel panel = new BudgetPanel(expenses);

        // Connect the Controller to the View
        new BudgetController(
            panel,
            budgetService,
            expenses
        );

        JFrame frame = new JFrame();
        frame.setContentPane(panel);
        frame.pack();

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
    void shouldDisplayBudgetPanel() {
        window.label(JLabelMatcher.withText("Manage Budgets"))
            .requireVisible();

        window.textBox("amountField").requireVisible();
        window.textBox("monthField").requireVisible();
        window.comboBox("categoryComboBox").requireVisible();
        window.button("addBudgetButton").requireVisible();
        window.table("budgetsTable").requireVisible();
    }

    @Test
    void shouldLoadSavedBudgetsIntoTable() {
        String[][] contents = window.table("budgetsTable").contents();

        assertThat(contents.length).isEqualTo(1);
        assertThat(contents[0][0]).isEqualTo("2026-12");
        assertThat(contents[0][1]).isEqualTo("Food");
        assertThat(contents[0][2]).isEqualTo("100.00");
        assertThat(contents[0][3]).isEqualTo("25.50");
        assertThat(contents[0][4]).isEqualTo("74.50");
    }
}
