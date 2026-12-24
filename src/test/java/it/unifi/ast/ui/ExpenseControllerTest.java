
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
    void shouldLoadExpensesWhenControllerIsCreated() {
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
}
