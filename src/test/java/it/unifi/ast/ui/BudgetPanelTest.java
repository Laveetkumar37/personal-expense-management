
package it.unifi.ast.ui;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import org.assertj.swing.fixture.DialogFixture;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JOptionPane;
import javax.swing.JFrame;
import java.util.concurrent.atomic.AtomicBoolean;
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
import java.lang.reflect.Field;
import javax.swing.JTable;
class BudgetPanelTest {

    private Robot robot;
    private FrameFixture window;
    private BudgetService budgetService;
    private BudgetPanel panel;
    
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
        panel = new BudgetPanel(expenses);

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
    @Test
    void shouldReturnNullWhenNoBudgetIsSelected() {
        assertThat(panel.getSelectedBudgetId()).isNull();
    }
    @Test
    void shouldReturnSelectedBudgetId() throws Exception {
        Field idField = Budget.class.getDeclaredField("id");
        idField.setAccessible(true);

        Budget budget = new Budget(
            new BigDecimal("100.00"),
            "Food",
            YearMonth.of(2026, 12)
        );
        idField.set(budget, 1L);

        panel.showAllBudgets(List.of(budget), new ArrayList<>());

        window.table("budgetsTable").selectRows(0);

        assertThat(panel.getSelectedBudgetId()).isEqualTo(1L);
    }
    @Test
    void shouldRemoveBudgetFromTableWhenDeleted() throws Exception {
        Field idField = Budget.class.getDeclaredField("id");
        idField.setAccessible(true);

        Budget budget = new Budget(
            new BigDecimal("100.00"),
            "Food",
            YearMonth.of(2026, 12)
        );
        idField.set(budget, 1L);

        panel.showAllBudgets(List.of(budget), new ArrayList<>());
        panel.budgetDeleted(1L, new ArrayList<>());

        assertThat(window.table("budgetsTable").rowCount()).isZero();
    }
    
    @Test
    void shouldAddBudgetToTable() {
        Budget budget = new Budget(
            new BigDecimal("200.00"),
            "Transport",
            YearMonth.of(2026, 12)
        );

        panel.budgetAdded(budget, new ArrayList<>());

        assertThat(window.table("budgetsTable").rowCount()).isEqualTo(2);
    }
    @Test
    void shouldClearAmountField() {
        window.textBox("amountField").enterText("250");

        panel.clearForm();

        assertThat(window.textBox("amountField").text()).isEmpty();
    }
    @Test
    void shouldReturnFormValues() {
        window.textBox("amountField").enterText("250.50");
        window.textBox("monthField").setText("2026-12");
        window.comboBox("categoryComboBox").selectItem("Food");

        assertThat(panel.getAmount()).isEqualTo("250.50");
        assertThat(panel.getMonth()).isEqualTo("2026-12");
        assertThat(panel.getCategory()).isEqualTo("Food");
    }
    @Test
    void shouldDisplayErrorMessage() {
        Thread dialogHandler = new Thread(() -> {
            try {
                Thread.sleep(500);
                for (java.awt.Window window : java.awt.Window.getWindows()) {
                    if (window instanceof java.awt.Dialog dialog && dialog.isShowing()) {
                        JOptionPane pane = (JOptionPane) ((javax.swing.JRootPane)
                            ((javax.swing.JDialog) dialog).getRootPane())
                            .getContentPane().getComponent(0);
                        assertThat(pane.getMessage()).isEqualTo("Budget could not be saved");
                        ((javax.swing.JDialog) dialog).dispose();
                        return;
                    }
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });

        dialogHandler.start();
        panel.showError("Budget could not be saved");

        try {
            dialogHandler.join();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
    @Test
    void shouldDisplaySuccessMessage() {
        Thread dialogHandler = new Thread(() -> {
            try {
                Thread.sleep(500);
                for (java.awt.Window window : java.awt.Window.getWindows()) {
                    if (window instanceof java.awt.Dialog dialog && dialog.isShowing()) {
                        JOptionPane pane = (JOptionPane) ((javax.swing.JDialog) dialog)
                            .getRootPane().getContentPane().getComponent(0);

                        assertThat(pane.getMessage()).isEqualTo("Budget saved successfully");
                        ((javax.swing.JDialog) dialog).dispose();
                        return;
                    }
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });

        dialogHandler.start();
        panel.showSuccess("Budget saved successfully");

        try {
            dialogHandler.join();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
    @Test
    void shouldReturnTrueWhenUserConfirmsBudgetDeletion() {
        Thread dialogHandler = new Thread(() -> {
            try {
                Thread.sleep(500);

                for (java.awt.Window window : java.awt.Window.getWindows()) {
                    if (window instanceof javax.swing.JDialog dialog
                            && dialog.isShowing()) {

                        JOptionPane pane = (JOptionPane) dialog
                            .getRootPane()
                            .getContentPane()
                            .getComponent(0);

                        pane.setValue(JOptionPane.YES_OPTION);
                        return;
                    }
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });

        dialogHandler.start();

        boolean result = panel.confirmBudgetDeletion();

        try {
            dialogHandler.join();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        assertThat(result).isTrue();
    }
    @Test
    void shouldReturnFalseWhenUserCancelsBudgetDeletion() {
        Thread dialogHandler = new Thread(() -> {
            try {
                Thread.sleep(500);

                for (java.awt.Window window : java.awt.Window.getWindows()) {
                    if (window instanceof javax.swing.JDialog dialog
                            && dialog.isShowing()) {

                        JOptionPane pane = (JOptionPane) dialog
                            .getRootPane()
                            .getContentPane()
                            .getComponent(0);

                        pane.setValue(JOptionPane.NO_OPTION);
                        return;
                    }
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });

        dialogHandler.start();

        boolean result = panel.confirmBudgetDeletion();

        try {
            dialogHandler.join();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        assertThat(result).isFalse();
    }
    @Test
    void shouldCallAddBudgetListenerWhenButtonIsClicked() {
        AtomicBoolean listenerCalled = new AtomicBoolean(false);

        panel.setAddBudgetListener(() -> listenerCalled.set(true));

        window.button("addBudgetButton").click();

        assertThat(listenerCalled).isTrue();
    }
    @Test
    void shouldCallDeleteBudgetListenerWhenButtonIsClicked() {
        AtomicBoolean listenerCalled = new AtomicBoolean(false);

        panel.setDeleteBudgetListener(() -> listenerCalled.set(true));

        window.button("deleteBudgetButton").click();

        assertThat(listenerCalled).isTrue();
    }
    @Test
    void shouldAllowButtonClicksWhenListenersAreNotRegistered() {
        BudgetPanel emptyPanel = new BudgetPanel(new ArrayList<>());

        JFrame frame = new JFrame();
        frame.setContentPane(emptyPanel);

        FrameFixture emptyWindow = new FrameFixture(robot, frame);
        emptyWindow.show();

        emptyWindow.button("addBudgetButton").click();
        emptyWindow.button("deleteBudgetButton").click();

        emptyWindow.cleanUp();
    }
    @Test
    void shouldRejectNullExpenses() {
        assertThatThrownBy(() -> new BudgetPanel(null))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessage("Expenses cannot be null");
    }
}
