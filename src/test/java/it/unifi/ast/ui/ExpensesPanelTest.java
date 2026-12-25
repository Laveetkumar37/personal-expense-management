
package it.unifi.ast.ui;
import org.assertj.swing.core.matcher.JLabelMatcher;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JFrame;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

import org.assertj.swing.core.BasicRobot;
import org.assertj.swing.core.Robot;
import org.assertj.swing.fixture.FrameFixture;

import it.unifi.ast.model.Expense;
import it.unifi.ast.service.ExpenseService;

class ExpensesPanelTest {

    private Robot robot;
    private FrameFixture window;
    private ExpenseService expenseService;

    @BeforeEach
    void setUp() {
        robot = BasicRobot.robotWithNewAwtHierarchy();

        expenseService = mock(ExpenseService.class);

        List<Expense> savedExpenses = List.of(
            new Expense(
                new BigDecimal("25.50"),
                "Lunch",
                LocalDate.of(2026, 12, 10),
                "Food"
            )
        );

        when(expenseService.getAllExpenses())
            .thenReturn(savedExpenses);

        ExpensesPanel panel = new ExpensesPanel(new ArrayList<>());

        new ExpenseController(panel, expenseService);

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
    void shouldDisplayExpensesPanel() {
        window.label(JLabelMatcher.withText("Manage Expenses")).requireVisible();
        window.textBox("descriptionTextField").requireVisible();
        window.textBox("amountTextField").requireVisible();
        window.textBox("dateTextField").requireVisible();
        window.comboBox("categoryComboBox").requireVisible();
        window.button("addExpenseButton").requireVisible();
        window.button("deleteExpenseButton").requireVisible();
        window.table("expensesTable").requireVisible();
    }

    @Test
    void shouldLoadSavedExpensesIntoTable() {
        String[][] contents = window.table("expensesTable").contents();

        assertThat(contents.length).isEqualTo(1);

        assertThat(contents[0][1]).isEqualTo("Lunch");
        assertThat(contents[0][2]).isEqualTo("Food");
    }
    @Test
    void shouldReturnNullWhenNoExpenseIsSelected() {

        ExpensesPanel panel = new ExpensesPanel(new ArrayList<>());

        assertThat(panel.getSelectedExpenseId()).isNull();
    }
}
