
package it.unifi.ast.model;

import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.Test;

class CategoryTest {

    @Test
    void shouldReturnNullIdBeforePersistence() {
        Category category = new Category("Food");

        assertNull(category.getId());
    }
}
