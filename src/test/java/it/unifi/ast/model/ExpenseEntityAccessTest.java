
package it.unifi.ast.model;

import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertEquals;
import java.math.BigDecimal;
import java.time.LocalDate;

import org.junit.jupiter.api.Test;

class ExpenseEntityAccessTest {

    @Test
    void shouldReturnNullIdBeforePersistence() {
        Expense expense = new Expense(
                new BigDecimal("25.50"),
                "Lunch"
        );

        assertNull(expense.getId());
    }

    @Test
    void shouldReturnCategoryEntity() {
        Expense expense = new Expense(
                new BigDecimal("25.50"),
                "Lunch",
                LocalDate.of(2026, 12, 22),
                "Food"
        );

        assertEquals("Food", expense.getCategoryEntity().getName());
    }

    @Test
    void shouldUpdateCategoryEntity() {
        Expense expense = new Expense(
                new BigDecimal("25.50"),
                "Lunch"
        );

        Category category = new Category("Transport");

        expense.setCategoryEntity(category);

        assertSame(category, expense.getCategoryEntity());
    }

    @Test
    void shouldRejectNullCategoryEntity() {
        Expense expense = new Expense(
                new BigDecimal("25.50"),
                "Lunch"
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> expense.setCategoryEntity(null)
        );
    }
}
