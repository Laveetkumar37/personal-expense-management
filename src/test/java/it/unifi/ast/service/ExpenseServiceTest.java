
package it.unifi.ast.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import it.unifi.ast.model.Expense;
import it.unifi.ast.repository.impl.JpaExpenseRepository;

class ExpenseServiceTest {

    private JpaExpenseRepository repository;
    private ExpenseService service;

    @BeforeEach
    void setUp() {
        repository = mock(JpaExpenseRepository.class);
        service = new ExpenseService(repository);
    }

    private Expense createExpense() {
        return new Expense(
            new BigDecimal("25.50"),
            "Groceries",
            LocalDate.of(2026, 11, 16),
            "Food"
        );
    }

    @Test
    void shouldRejectNullRepository() {
        assertThrows(
            IllegalArgumentException.class,
            () -> new ExpenseService(null)
        );
    }

    @Test
    void shouldAddExpense() {
        Expense expense = createExpense();

        when(repository.save(expense)).thenReturn(expense);

        Expense result = service.addExpense(expense);

        assertNotNull(result);
        assertEquals(expense, result);
        verify(repository).save(expense);
    }

    @Test
    void shouldRejectNullExpense() {
        assertThrows(
            IllegalArgumentException.class,
            () -> service.addExpense(null)
        );

        verify(repository, never()).save(any());
    }

    @Test
    void shouldGetAllExpenses() {
        List<Expense> expenses = List.of(createExpense());

        when(repository.findAll()).thenReturn(expenses);

        List<Expense> result = service.getAllExpenses();

        assertEquals(1, result.size());
        assertEquals(expenses, result);
        verify(repository).findAll();
    }

    @Test
    void shouldGetExpenseById() {
        Expense expense = createExpense();

        when(repository.findById(1L))
            .thenReturn(Optional.of(expense));

        Optional<Expense> result = service.getExpenseById(1L);

        assertTrue(result.isPresent());
        assertEquals(expense, result.get());
        verify(repository).findById(1L);
    }

    @Test
    void shouldReturnEmptyWhenExpenseDoesNotExist() {
        when(repository.findById(99L))
            .thenReturn(Optional.empty());

        Optional<Expense> result = service.getExpenseById(99L);

        assertTrue(result.isEmpty());
        verify(repository).findById(99L);
    }

    @Test
    void shouldRejectNullExpenseId() {
        assertThrows(
            IllegalArgumentException.class,
            () -> service.getExpenseById(null)
        );

        verify(repository, never()).findById(any());
    }

    @Test
    void shouldDeleteExpense() {
        when(repository.deleteById(1L)).thenReturn(true);

        boolean result = service.deleteExpense(1L);

        assertTrue(result);
        verify(repository).deleteById(1L);
    }

    @Test
    void shouldReturnFalseWhenExpenseCannotBeDeleted() {
        when(repository.deleteById(99L)).thenReturn(false);

        boolean result = service.deleteExpense(99L);

        assertFalse(result);
        verify(repository).deleteById(99L);
    }

    @Test
    void shouldRejectNullIdWhenDeletingExpense() {
        assertThrows(
            IllegalArgumentException.class,
            () -> service.deleteExpense(null)
        );

        verify(repository, never()).deleteById(any());
    }
}
