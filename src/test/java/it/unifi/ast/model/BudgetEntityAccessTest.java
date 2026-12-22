
package it.unifi.ast.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.time.YearMonth;

import org.junit.jupiter.api.Test;

class BudgetEntityAccessTest {

    @Test
    void shouldReturnNullIdBeforePersistence() {
        Budget budget = new Budget(
                new BigDecimal("500.00"),
                "Food",
                YearMonth.of(2026, 12)
        );

        assertNull(budget.getId());
    }

    @Test
    void shouldReturnCategoryEntity() {
        Budget budget = new Budget(
                new BigDecimal("500.00"),
                "Food",
                YearMonth.of(2026, 12)
        );

        assertEquals("Food", budget.getCategoryEntity().getName());
    }

    @Test
    void shouldUpdateCategoryEntity() {
        Budget budget = new Budget(
                new BigDecimal("500.00"),
                "Food",
                YearMonth.of(2026, 12)
        );

        Category category = new Category("Transport");

        budget.setCategoryEntity(category);

        assertSame(category, budget.getCategoryEntity());
    }

    @Test
    void shouldRejectNullCategoryEntity() {
        Budget budget = new Budget(
                new BigDecimal("500.00"),
                "Food",
                YearMonth.of(2026, 12)
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> budget.setCategoryEntity(null)
        );
    }
}
