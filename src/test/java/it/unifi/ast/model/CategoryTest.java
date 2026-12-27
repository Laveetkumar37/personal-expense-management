package it.unifi.ast.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class CategoryTest {

    @Test
    void shouldReturnNullIdBeforePersistence() {
        Category category = new Category("Food");

        assertNull(category.getId());
    }

    @Test
    void shouldReturnCategoryName() {
        Category category = new Category("Food");

        assertEquals("Food", category.getName());
    }

    @Test
    void shouldTrimCategoryName() {
        Category category = new Category("  Food  ");

        assertEquals("Food", category.getName());
    }

    @Test
    void shouldRejectNullCategoryName() {
        assertThrows(IllegalArgumentException.class,
                () -> new Category(null));
    }

    @Test
    void shouldRejectBlankCategoryName() {
        assertThrows(IllegalArgumentException.class,
                () -> new Category("   "));
    }
}