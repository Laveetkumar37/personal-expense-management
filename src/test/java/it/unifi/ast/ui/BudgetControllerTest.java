
package it.unifi.ast.ui;

import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;
import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import it.unifi.ast.model.Budget;
import it.unifi.ast.model.Expense;
import it.unifi.ast.service.BudgetService;

class BudgetControllerTest {

    private BudgetView view;
    private BudgetService budgetService;
    private List<Expense> expenses;

    @BeforeEach
    void setUp() {
        view = mock(BudgetView.class);
        budgetService = mock(BudgetService.class);
        expenses = new ArrayList<>();

        when(budgetService.getAllBudgets())
                .thenReturn(new ArrayList<>());
    }

    @Test
    void shouldLoadBudgetsWhenControllerIsCreated() {

        new BudgetController(view, budgetService, expenses);

        verify(view).setAddBudgetListener(any(Runnable.class));
        verify(budgetService).getAllBudgets();
        verify(view).showAllBudgets(anyList(), same(expenses));
    }

    @Test
    void shouldAddValidBudgetSuccessfully() {

        BudgetController controller =
                new BudgetController(view, budgetService, expenses);

        when(view.getAmount()).thenReturn("250.00");
        when(view.getCategory()).thenReturn("Food");
        when(view.getMonth()).thenReturn("2026-12");

        controller.addBudget();

        verify(budgetService).addBudget(any(Budget.class));
        verify(view).budgetAdded(any(Budget.class), same(expenses));
        verify(view).clearForm();
        verify(view).showSuccess("Budget added successfully!");
    }

    @Test
    void shouldRejectInvalidAmount() {

        BudgetController controller =
                new BudgetController(view, budgetService, expenses);

        when(view.getAmount()).thenReturn("invalid");

        controller.addBudget();

        verify(view).showError(anyString());
        verify(budgetService, never()).addBudget(any(Budget.class));
    }

    @Test
    void shouldDisplayErrorWhenServiceFails() {

        BudgetController controller =
                new BudgetController(view, budgetService, expenses);

        when(view.getAmount()).thenReturn("250.00");
        when(view.getCategory()).thenReturn("Food");
        when(view.getMonth()).thenReturn("2026-12");

        doThrow(new RuntimeException("Database unavailable"))
                .when(budgetService).addBudget(any(Budget.class));

        controller.addBudget();

        verify(view).showError("Database unavailable");
        verify(view, never()).clearForm();
        verify(view, never()).showSuccess(anyString());
    }
}
