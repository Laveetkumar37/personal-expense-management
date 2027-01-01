
package it.unifi.ast.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.UUID;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.testcontainers.containers.MySQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import it.unifi.ast.model.Budget;
import it.unifi.ast.persistence.JpaUtil;
import it.unifi.ast.repository.impl.JpaBudgetRepository;
import static org.junit.jupiter.api.Assertions.assertThrows;

@Testcontainers
class BudgetRepositoryIntegrationTest {

	@Container
	@SuppressWarnings("resource") // Container lifecycle managed by Testcontainers.
	private static final MySQLContainer<?> MYSQL =
	        new MySQLContainer<>("mysql:8.4")
	                .withDatabaseName("budget_test_db")
	                .withUsername("testuser")
	                .withPassword("testpass")
	                .withCommand("--log-bin-trust-function-creators=1");

    private final JpaBudgetRepository repository = new JpaBudgetRepository();

    @BeforeAll
    static void configureDatabase() {
        System.setProperty("DB_URL", MYSQL.getJdbcUrl());
        System.setProperty("DB_USER", MYSQL.getUsername());
        System.setProperty("DB_PASSWORD", MYSQL.getPassword());
    }

    @AfterAll
    static void closeDatabase() {
        JpaUtil.close();
        System.clearProperty("DB_URL");
        System.clearProperty("DB_USER");
        System.clearProperty("DB_PASSWORD");
    }

    private Budget createBudget() {
        return new Budget(new BigDecimal("500.00"), "Food-" + UUID.randomUUID(), YearMonth.now());
    }

    @Test
    void shouldSaveBudget() {
        Budget budget = repository.save(createBudget());

        assertNotNull(budget.getId());
    }

    @Test
    void shouldFindBudgetById() {
        Budget saved = repository.save(createBudget());

        var result = repository.findById(saved.getId());

        assertTrue(result.isPresent());
        assertEquals(saved.getId(), result.get().getId());
        assertEquals(saved.getAmount(), result.get().getAmount());
    }

    @Test
    void shouldFindAllBudgets() {
        Budget saved = repository.save(createBudget());

        var budgets = repository.findAll();

        assertTrue(budgets.stream().anyMatch(b -> b.getId().equals(saved.getId())));
    }

    @Test
    void shouldDeleteBudget() {
        Budget saved = repository.save(createBudget());

        boolean deleted = repository.deleteById(saved.getId());

        assertTrue(deleted);
        assertFalse(repository.findById(saved.getId()).isPresent());
    }

    @Test
    void shouldRejectNullBudget() {
        assertThrows(IllegalArgumentException.class, () -> repository.save(null));
    }

    @Test
    void shouldRejectNullIdWhenFindingBudget() {
        assertThrows(IllegalArgumentException.class, () -> repository.findById(null));
    }

    @Test
    void shouldReturnEmptyWhenBudgetDoesNotExist() {
        var result = repository.findById(Long.MAX_VALUE);

        assertTrue(result.isEmpty());
    }

    @Test
    void shouldRejectNullIdWhenDeletingBudget() {
        assertThrows(IllegalArgumentException.class, () -> repository.deleteById(null));
    }

    @Test
    void shouldReturnFalseWhenBudgetDoesNotExist() {
        boolean deleted = repository.deleteById(Long.MAX_VALUE);

        assertFalse(deleted);
    }

    @Test
    void shouldReuseExistingCategoryWhenSavingBudget() {
        String categoryName = "Shared-" + UUID.randomUUID();

        Budget first = repository.save(new Budget(new BigDecimal("500.00"), categoryName, YearMonth.now()));

        Budget second = repository.save(new Budget(new BigDecimal("700.00"), categoryName, YearMonth.now()));

        assertEquals(first.getCategoryEntity().getId(), second.getCategoryEntity().getId());
    }

    @Test
    void shouldHandleDatabaseExceptionWhenSavingBudget() {
        Budget budget = new Budget(new BigDecimal("500.00"), "X".repeat(101), YearMonth.now());

        assertThrows(RuntimeException.class, () -> repository.save(budget));
    }

    @Test
    void shouldHandleDatabaseExceptionWhenDeletingBudget() throws Exception {
        Budget saved = repository.save(createBudget());

        try {
            try (var connection = MYSQL.createConnection(""); var statement = connection.createStatement()) {

                statement.execute("CREATE TRIGGER reject_budget_delete " + "BEFORE DELETE ON budgets "
                        + "FOR EACH ROW SIGNAL SQLSTATE '45000' " + "SET MESSAGE_TEXT = 'Delete rejected for testing'");
            }

            assertThrows(RuntimeException.class, () -> repository.deleteById(saved.getId()));

        } finally {
            try (var connection = MYSQL.createConnection(""); var statement = connection.createStatement()) {

                statement.execute("DROP TRIGGER IF EXISTS reject_budget_delete");
            }
        }
    }
}
