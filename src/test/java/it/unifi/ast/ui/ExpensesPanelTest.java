
package it.unifi.ast.ui;
import org.assertj.swing.core.matcher.JLabelMatcher;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import java.util.concurrent.atomic.AtomicInteger;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JFrame;
import java.lang.reflect.Field;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.assertThat;
import javax.swing.SwingUtilities;
import org.assertj.swing.core.BasicRobot;
import org.assertj.swing.core.Robot;
import org.assertj.swing.fixture.FrameFixture;
import java.util.concurrent.atomic.AtomicReference;
import org.assertj.swing.fixture.DialogFixture;
import org.assertj.swing.core.matcher.JButtonMatcher;
import it.unifi.ast.model.Expense;
import it.unifi.ast.service.ExpenseService;
import javax.swing.JDialog;
import org.assertj.swing.core.GenericTypeMatcher;
import org.assertj.swing.finder.WindowFinder;
import java.awt.Window;
class ExpensesPanelTest {

    private Robot robot;
    private FrameFixture window;
    private ExpenseService expenseService;
    private ExpensesPanel panel;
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

        panel = new ExpensesPanel(new ArrayList<>());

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
    @Test
    void shouldReturnFormValues() {
        window.textBox("descriptionTextField").enterText("Groceries");
        window.textBox("amountTextField").enterText("45.50");
        window.textBox("dateTextField").enterText("2026-12-26");
        window.comboBox("categoryComboBox").selectItem("Food");

        assertThat(panel.getDescription()).isEqualTo("Groceries");
        assertThat(panel.getAmount()).isEqualTo("45.50");
        assertThat(panel.getDate()).isEqualTo("2026-12-26");
        assertThat(panel.getCategory()).isEqualTo("Food");
    }
    @Test
    void shouldClearFormFields() {
        window.textBox("descriptionTextField").enterText("Groceries");
        window.textBox("amountTextField").enterText("45.50");
        window.textBox("dateTextField").enterText("2026-12-26");

        panel.clearForm();

        assertThat(panel.getDescription()).isEmpty();
        assertThat(panel.getAmount()).isEmpty();
        assertThat(panel.getDate()).isEmpty();
    }
    @Test
    void shouldAddExpenseToTable() {
        Expense expense = new Expense(
                new BigDecimal("45.50"),
                "Groceries",
                LocalDate.of(2026, 12, 26),
                "Food"
        );

        panel.expenseAdded(expense);

        assertThat(window.table("expensesTable")
                .contents()[1][1]).isEqualTo("Groceries");
    }
    @Test
    void shouldDeleteExpenseFromTable() throws Exception {
        Expense expense = panelExpenseForDeletion();

        panel.expenseDeleted(expense.getId());

        assertThat(window.table("expensesTable").rowCount()).isZero();
    }
    private Expense panelExpenseForDeletion() throws Exception {
        Expense expense = new Expense(
                new BigDecimal("25.50"),
                "Lunch",
                LocalDate.of(2026, 12, 10),
                "Food"
        );

        Field idField = Expense.class.getDeclaredField("id");
        idField.setAccessible(true);
        idField.set(expense, 1L);

        panel.showAllExpenses(List.of(expense));

        return expense;
    }
    @Test
    void shouldThrowExceptionWhenExpensesListIsNull() {
        assertThatThrownBy(() -> new ExpensesPanel(null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Expenses cannot be null");
    }
    @Test
    void shouldReturnSelectedExpenseId() throws Exception {
        panelExpenseForDeletion();

        window.table("expensesTable").selectRows(0);

        assertThat(panel.getSelectedExpenseId()).isEqualTo(1L);
    }
    @Test
    void shouldClearTableWhenNoExpensesAreAvailable() throws Exception {
        SwingUtilities.invokeAndWait(() -> panel.showAllExpenses(List.of()));

        assertThat(window.table("expensesTable").rowCount()).isZero();
    }
    @Test
    void shouldKeepExpensesWhenDeletedIdDoesNotMatch() throws Exception {
        SwingUtilities.invokeAndWait(() -> panel.expenseDeleted(-1L));

        assertThat(window.table("expensesTable").rowCount()).isEqualTo(1);
    }
    @Test
    void shouldCallAddExpenseListenerWhenButtonIsClicked() throws Exception {
        AtomicInteger counter = new AtomicInteger(0);

        panel.setAddExpenseListener(counter::incrementAndGet);

        var addButton = window.button("addExpenseButton").target();

        SwingUtilities.invokeAndWait(addButton::doClick);

        assertThat(counter.get()).isEqualTo(1);
    }
    @Test
    void shouldCallDeleteExpenseListenerWhenButtonIsClicked() throws Exception {
        AtomicInteger counter = new AtomicInteger(0);

        panel.setDeleteExpenseListener(counter::incrementAndGet);

        var deleteButton = window.button("deleteExpenseButton").target();

        SwingUtilities.invokeAndWait(deleteButton::doClick);

        assertThat(counter.get()).isEqualTo(1);
    }
    @Test
    void shouldNotFailWhenDeleteExpenseListenerIsNull() {
        panel.setDeleteExpenseListener(null);

        window.button("deleteExpenseButton").click();

        assertThat(window.button("deleteExpenseButton").isEnabled()).isTrue();
    }
    @Test
    void shouldNotFailWhenAddExpenseListenerIsNull() {
        panel.setAddExpenseListener(null);

        window.button("addExpenseButton").click();

        assertThat(window.button("addExpenseButton").isEnabled()).isTrue();
    }
    @Test
    void shouldReturnTrueWhenExpenseDeletionIsConfirmed() throws Exception {
        AtomicReference<Boolean> result = new AtomicReference<>();

        Thread dialogThread = new Thread(
                () -> result.set(panel.confirmExpenseDeletion())
        );

        dialogThread.start();

        DialogFixture dialog = WindowFinder.findDialog(
                new GenericTypeMatcher<JDialog>(JDialog.class) {
                    @Override
                    protected boolean isMatching(JDialog candidate) {
                        return "Confirm Expense Deletion".equals(candidate.getTitle())
                                && candidate.isShowing();
                    }
                }
        ).withTimeout(5000).using(robot);

        dialog.button(JButtonMatcher.withText("Yes")).click();

        dialogThread.join();

        assertThat(result.get()).isTrue();
    }
    @Test
    void shouldReturnFalseWhenExpenseDeletionIsCancelled() throws Exception {
        AtomicReference<Boolean> result = new AtomicReference<>();

        Thread dialogThread = new Thread(
                () -> result.set(panel.confirmExpenseDeletion())
        );

        dialogThread.start();

        DialogFixture dialog = WindowFinder.findDialog(
                new GenericTypeMatcher<JDialog>(JDialog.class) {
                    @Override
                    protected boolean isMatching(JDialog candidate) {
                        return "Confirm Expense Deletion".equals(candidate.getTitle())
                                && candidate.isShowing();
                    }
                }
        ).withTimeout(5000).using(robot);

        dialog.button(JButtonMatcher.withText("No")).click();

        dialogThread.join();

        assertThat(result.get()).isFalse();
    }
    @Test
    void shouldDisplaySuccessMessage() {
        Thread dialogThread = new Thread(() -> {
            try {
                Thread.sleep(1000);

                for (Window window : Window.getWindows()) {
                    if (window instanceof JDialog dialog && dialog.isShowing()) {
                        dialog.dispose();
                    }
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });

        dialogThread.start();

        panel.showSuccess("Expense saved successfully!");

        assertThat(dialogThread.isAlive()).isFalse();
    }
    @Test
    void shouldDisplayErrorMessage() {
        Thread dialogThread = new Thread(() -> {
            try {
                Thread.sleep(1000);

                for (Window window : Window.getWindows()) {
                    if (window instanceof JDialog dialog && dialog.isShowing()) {
                        dialog.dispose();
                    }
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });

        dialogThread.start();

        panel.showError("Unable to save expense!");

        assertThat(dialogThread.isAlive()).isFalse();
    }
}
