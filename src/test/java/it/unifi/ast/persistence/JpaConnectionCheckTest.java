
package it.unifi.ast.persistence;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.testcontainers.containers.MySQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@Testcontainers(disabledWithoutDocker = true)
class JpaConnectionCheckTest {

	@Container
	@SuppressWarnings("resource") // Lifecycle managed by Testcontainers JUnit extension.
	private static final MySQLContainer<?> MYSQL = new MySQLContainer<>("mysql:8.0")
	        .withDatabaseName("personal_expense_db")
	        .withUsername("testuser")
	        .withPassword("testpassword");

    private String previousUser;
    private String previousPassword;
    private String previousUrl;

    @BeforeEach
    void configureDatabaseProperties() {
        previousUser = System.getProperty("DB_USER");
        previousPassword = System.getProperty("DB_PASSWORD");
        previousUrl = System.getProperty("DB_URL");

        System.setProperty("DB_USER", MYSQL.getUsername());
        System.setProperty("DB_PASSWORD", MYSQL.getPassword());
        System.setProperty("DB_URL", MYSQL.getJdbcUrl());
    }

    @AfterEach
    void restoreDatabaseProperties() {
        JpaUtil.close();

        restoreProperty("DB_USER", previousUser);
        restoreProperty("DB_PASSWORD", previousPassword);
        restoreProperty("DB_URL", previousUrl);
    }

    @Test
    void shouldConnectAndExecuteQuerySuccessfully() {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        PrintStream originalOut = System.out;

        try (PrintStream capturedOut = new PrintStream(output, true, StandardCharsets.UTF_8)) {

            System.setOut(capturedOut);

            JpaConnectionCheck.main(new String[] {});

        } finally {
            System.setOut(originalOut);
        }

        String result = output.toString(StandardCharsets.UTF_8);

        assertTrue(result.contains("MySQL connection successful!"));
        assertTrue(result.contains("Query result: 1"));
    }

    @Test
    void shouldHandleDatabaseConnectionFailure() {
        System.setProperty("DB_URL", "jdbc:mysql://127.0.0.1:1/personal_expense_db");

        ByteArrayOutputStream output = new ByteArrayOutputStream();
        PrintStream originalErr = System.err;

        try (PrintStream capturedErr = new PrintStream(output, true, StandardCharsets.UTF_8)) {

            System.setErr(capturedErr);

            JpaConnectionCheck.main(new String[] {});

        } finally {
            System.setErr(originalErr);
        }

        String result = output.toString(StandardCharsets.UTF_8);

        assertTrue(result.contains("Database connection failed:"));
    }

    private void restoreProperty(String key, String previousValue) {
        if (previousValue == null) {
            System.clearProperty(key);
        } else {
            System.setProperty(key, previousValue);
        }
    }

    @Test
    void shouldInstantiateJpaConnectionCheck() {
        JpaConnectionCheck connectionCheck = new JpaConnectionCheck();

        assertNotNull(connectionCheck);
    }
}
