
package it.unifi.ast.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import it.unifi.ast.model.Budget;
import it.unifi.ast.repository.impl.JpaBudgetRepository;

class BudgetServiceTest {

    private JpaBudgetRepository budgetRepository;
    private BudgetService budgetService;

    @BeforeEach
    void setUp() {
        budgetRepository = mock(JpaBudgetRepository.class);
        budgetService = new BudgetService(budgetRepository);
    }

    @Test
    void shouldRejectNullRepository() {
        assertThrows(
            IllegalArgumentException.class,
            () -> new BudgetService(null)
        );
    }

    @Test
    void shouldAddBudgetSuccessfully() {
        Budget budget = mock(Budget.class);

        when(budgetRepository.save(budget)).thenReturn(budget);

        Budget result = budgetService.addBudget(budget);

        assertSame(budget, result);
        verify(budgetRepository).save(budget);
    }

    @Test
    void shouldRejectNullBudget() {
        assertThrows(
            IllegalArgumentException.class,
            () -> budgetService.addBudget(null)
        );

        verify(budgetRepository, never()).save(any());
    }

    @Test
    void shouldReturnAllBudgets() {
        List<Budget> budgets = List.of(
            mock(Budget.class),
            mock(Budget.class)
        );

        when(budgetRepository.findAll()).thenReturn(budgets);

        List<Budget> result = budgetService.getAllBudgets();

        assertEquals(2, result.size());
        assertSame(budgets, result);
        verify(budgetRepository).findAll();
    }

    @Test
    void shouldReturnBudgetById() {
        Budget budget = mock(Budget.class);

        when(budgetRepository.findById(1L))
            .thenReturn(Optional.of(budget));

        Optional<Budget> result = budgetService.getBudgetById(1L);

        assertTrue(result.isPresent());
        assertSame(budget, result.get());
        verify(budgetRepository).findById(1L);
    }

    @Test
    void shouldReturnEmptyWhenBudgetDoesNotExist() {
        when(budgetRepository.findById(99L))
            .thenReturn(Optional.empty());

        Optional<Budget> result = budgetService.getBudgetById(99L);

        assertTrue(result.isEmpty());
        verify(budgetRepository).findById(99L);
    }

    @Test
    void shouldRejectNullBudgetIdWhenSearching() {
        assertThrows(
            IllegalArgumentException.class,
            () -> budgetService.getBudgetById(null)
        );

        verify(budgetRepository, never()).findById(any());
    }

    @Test
    void shouldDeleteBudgetSuccessfully() {
        when(budgetRepository.deleteById(1L)).thenReturn(true);

        boolean result = budgetService.deleteBudget(1L);

        assertTrue(result);
        verify(budgetRepository).deleteById(1L);
    }

    @Test
    void shouldReturnFalseWhenBudgetDeletionFails() {
        when(budgetRepository.deleteById(99L)).thenReturn(false);

        boolean result = budgetService.deleteBudget(99L);

        assertFalse(result);
        verify(budgetRepository).deleteById(99L);
    }

    @Test
    void shouldRejectNullBudgetIdWhenDeleting() {
        assertThrows(
            IllegalArgumentException.class,
            () -> budgetService.deleteBudget(null)
        );

        verify(budgetRepository, never()).deleteById(any());
    }
}
