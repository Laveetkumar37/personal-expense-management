
package it.unifi.ast.ui;

import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.any;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import it.unifi.ast.model.Expense;
import it.unifi.ast.service.ExpenseService;

class ExpenseControllerTest {

    private ExpenseView view;
    private ExpenseService expenseService;
    private ExpenseController controller;

    @BeforeEach
    void setUp() {
        view = mock(ExpenseView.class);
        expenseService = mock(ExpenseService.class);

        when(expenseService.getAllExpenses())
            .thenReturn(List.of());

        controller = new ExpenseController(view, expenseService);
    }

    @Test
    void shouldLoadExpensesWhenLoadExpensesIsCalled() {
        controller.loadExpenses();

        verify(expenseService).getAllExpenses();
        verify(view).showAllExpenses(List.of());
    }

    @Test
    void shouldAddValidExpenseSuccessfully() {
        Expense savedExpense = new Expense(
            new BigDecimal("25.50"),
            "Lunch",
            LocalDate.of(2026, 12, 24),
            "Food"
        );

        when(view.getDescription()).thenReturn("Lunch");
        when(view.getAmount()).thenReturn("25.50");
        when(view.getCategory()).thenReturn("Food");
        when(view.getDate()).thenReturn("2026-12-24");

        when(expenseService.addExpense(any(Expense.class)))
            .thenReturn(savedExpense);

        controller.addExpense();

        verify(expenseService).addExpense(any(Expense.class));
        verify(view).expenseAdded(savedExpense);
        verify(view).clearForm();
        verify(view).showSuccess("Expense added successfully!");
    }

    @Test
    void shouldRejectInvalidAmount() {
        when(view.getDescription()).thenReturn("Lunch");
        when(view.getAmount()).thenReturn("invalid");

        controller.addExpense();

        verify(expenseService, never())
            .addExpense(any(Expense.class));

        verify(view).showError(any(String.class));
    }

    @Test
    void shouldDisplayErrorWhenServiceFails() {
        when(view.getDescription()).thenReturn("Lunch");
        when(view.getAmount()).thenReturn("25.50");
        when(view.getCategory()).thenReturn("Food");
        when(view.getDate()).thenReturn("2026-12-24");

        when(expenseService.addExpense(any(Expense.class)))
            .thenThrow(new RuntimeException("Database error"));

        controller.addExpense();

        verify(view).showError("Database error");
        verify(view, never()).clearForm();
    }
    @Test
    void shouldDisplayErrorWhenNoExpenseIsSelected() {

        when(view.getSelectedExpenseId()).thenReturn(null);

        controller.deleteExpense();

        verify(view).showError(
            "Please select an expense to delete."
        );

        verify(view, never()).confirmExpenseDeletion();

        verify(expenseService, never()).deleteExpense(anyLong());
    }
    @Test
    void shouldDeleteExpenseSuccessfully() {

        Long expenseId = 1L;

        when(view.getSelectedExpenseId()).thenReturn(expenseId);
        when(view.confirmExpenseDeletion()).thenReturn(true);
        when(expenseService.deleteExpense(expenseId)).thenReturn(true);

        controller.deleteExpense();

        verify(expenseService).deleteExpense(expenseId);

        verify(view).expenseDeleted(expenseId);

        verify(view).showSuccess("Expense deleted successfully!");
    }
    @Test
    void shouldNotDeleteExpenseWhenUserCancels() {

        Long expenseId = 1L;

        when(view.getSelectedExpenseId()).thenReturn(expenseId);
        when(view.confirmExpenseDeletion()).thenReturn(false);

        controller.deleteExpense();

        verify(view).confirmExpenseDeletion();

        verify(expenseService, never()).deleteExpense(anyLong());

        verify(view, never()).expenseDeleted(anyLong());
        verify(view, never()).showSuccess(anyString());
    }
    @Test
    void shouldDisplayErrorWhenExpenseDeletionFails() {

        Long expenseId = 1L;

        when(view.getSelectedExpenseId()).thenReturn(expenseId);
        when(view.confirmExpenseDeletion()).thenReturn(true);
        when(expenseService.deleteExpense(expenseId)).thenReturn(false);

        controller.deleteExpense();

        verify(expenseService).deleteExpense(expenseId);

        verify(view).showError("Could not delete expense.");

        verify(view, never()).expenseDeleted(anyLong());
        verify(view, never()).showSuccess(anyString());
    }
    @Test
    void shouldDisplayErrorWhenLoadingExpensesFails() {

        when(expenseService.getAllExpenses())
                .thenThrow(new RuntimeException("Database unavailable"));

        clearInvocations(view);

        controller.loadExpenses();

        verify(view).showError("Database unavailable");

        verify(view, never()).showAllExpenses(anyList());
    }
    
    @Test
    void shouldRejectNullDependencies() {

        org.junit.jupiter.api.Assertions.assertThrows(
                IllegalArgumentException.class,
                () -> new ExpenseController(null, expenseService)
        );

        org.junit.jupiter.api.Assertions.assertThrows(
                IllegalArgumentException.class,
                () -> new ExpenseController(view, null)
        );
    }
    @Test
    void shouldDisplayErrorWhenExpenseDeletionThrowsException() {

        Long expenseId = 1L;

        when(view.getSelectedExpenseId()).thenReturn(expenseId);
        when(view.confirmExpenseDeletion()).thenReturn(true);

        when(expenseService.deleteExpense(expenseId))
                .thenThrow(new RuntimeException("Database unavailable"));

        controller.deleteExpense();

        verify(view).showError(
                "Could not delete expense: Database unavailable"
        );

        verify(view, never()).expenseDeleted(anyLong());
        verify(view, never()).showSuccess(anyString());
    }
}
