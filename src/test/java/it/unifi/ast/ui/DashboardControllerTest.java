package it.unifi.ast.ui;

import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import it.unifi.ast.model.Expense;
import it.unifi.ast.service.BudgetService;
import it.unifi.ast.service.ExpenseService;

class DashboardControllerTest {

    private DashboardView view;
    private ExpenseService expenseService;
    private BudgetService budgetService;

    @BeforeEach
    void setUp() {
        view = mock(DashboardView.class);
        expenseService = mock(ExpenseService.class);
        budgetService = mock(BudgetService.class);

        when(expenseService.getAllExpenses())
                .thenReturn(new ArrayList<>());

        when(budgetService.getAllBudgets())
                .thenReturn(new ArrayList<>());
    }
    @Test
    void shouldLoadDashboardWithEmptyData() {

        DashboardController controller =
                new DashboardController(view, expenseService, budgetService);

        controller.loadDashboard();

        verify(view).displayDashboard(
                eq(java.math.BigDecimal.ZERO),
                eq(java.math.BigDecimal.ZERO),
                eq(java.math.BigDecimal.ZERO),
                argThat(List::isEmpty)
        );
    }
    @Test
    void shouldDisplayOnlyFiveMostRecentExpenses() {

        List<Expense> expenses = Arrays.asList(
                new Expense(new BigDecimal("10"), "Expense 1",
                        LocalDate.of(2026, 12, 1), "Food"),
                new Expense(new BigDecimal("20"), "Expense 2",
                        LocalDate.of(2026, 12, 2), "Food"),
                new Expense(new BigDecimal("30"), "Expense 3",
                        LocalDate.of(2026, 12, 3), "Food"),
                new Expense(new BigDecimal("40"), "Expense 4",
                        LocalDate.of(2026, 12, 4), "Food"),
                new Expense(new BigDecimal("50"), "Expense 5",
                        LocalDate.of(2026, 12, 5), "Food"),
                new Expense(new BigDecimal("60"), "Expense 6",
                        LocalDate.of(2026, 12, 6), "Food")
        );

        when(expenseService.getAllExpenses()).thenReturn(expenses);

        DashboardController controller =
                new DashboardController(view, expenseService, budgetService);

        controller.loadDashboard();

        verify(view).displayDashboard(
                eq(new BigDecimal("210")),
                eq(BigDecimal.ZERO),
                eq(BigDecimal.ZERO),
                argThat(recent ->
                        recent.size() == 5 &&
                        recent.get(0).getDescription().equals("Expense 6") &&
                        recent.get(4).getDescription().equals("Expense 2")
                )
        );
    }
    @Test
    void shouldRejectNullDependencies() {

        assertThrows(
                IllegalArgumentException.class,
                () -> new DashboardController(null, expenseService, budgetService)
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> new DashboardController(view, null, budgetService)
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> new DashboardController(view, expenseService, null)
        );
    }
    
    @Test
    void shouldDisplayErrorWhenExpenseServiceFails() {

        when(expenseService.getAllExpenses())
                .thenThrow(new RuntimeException("Database unavailable"));

        DashboardController controller =
                new DashboardController(view, expenseService, budgetService);

        controller.loadDashboard();

        verify(view).showError("Database unavailable");

        verify(view, never()).displayDashboard(
                any(), any(), any(), anyList()
        );
    }
    
    @Test
    void shouldDisplayErrorWhenBudgetServiceFails() {

        when(budgetService.getAllBudgets())
                .thenThrow(new RuntimeException("Budget database unavailable"));

        DashboardController controller =
                new DashboardController(view, expenseService, budgetService);

        controller.loadDashboard();

        verify(view).showError("Budget database unavailable");

        verify(view, never()).displayDashboard(
                any(), any(), any(), anyList()
        );
    }
}