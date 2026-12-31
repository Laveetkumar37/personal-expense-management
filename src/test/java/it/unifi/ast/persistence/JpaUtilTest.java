
package it.unifi.ast.persistence;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Map;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.testcontainers.containers.MySQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import jakarta.persistence.EntityManagerFactory;

@Testcontainers(disabledWithoutDocker = true)
class JpaUtilTest {

    @Container
    private static final MySQLContainer<?> MYSQL =
            new MySQLContainer<>("mysql:8.0")
                    .withDatabaseName("personal_expense_db")
                    .withUsername("testuser")
                    .withPassword("testpassword");

    private String previousUser;
    private String previousPassword;
    private String previousUrl;

    @BeforeEach
    void configureDatabaseProperties() {
        JpaUtil.close();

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
    void shouldCreateEntityManagerFactoryWhenCredentialsAreProvided() {
        EntityManagerFactory factory = JpaUtil.getEntityManagerFactory();

        assertNotNull(factory);
        assertTrue(factory.isOpen());
    }

    @Test
    void shouldReturnCachedEntityManagerFactory() {
        EntityManagerFactory first = JpaUtil.getEntityManagerFactory();
        EntityManagerFactory second = JpaUtil.getEntityManagerFactory();

        assertSame(first, second);
    }

    @Test
    void shouldCloseEntityManagerFactoryWhenOpen() {
        EntityManagerFactory factory = JpaUtil.getEntityManagerFactory();

        assertTrue(factory.isOpen());

        JpaUtil.close();

        assertFalse(factory.isOpen());
    }

    @Test
    void shouldNotCloseEntityManagerFactoryWhenAlreadyClosed() {
        EntityManagerFactory factory = JpaUtil.getEntityManagerFactory();

        factory.close();

        assertFalse(factory.isOpen());

        JpaUtil.close();

        assertFalse(factory.isOpen());
    }

    @Test
    void shouldCreateNewFactoryAfterClosingPreviousFactory() {
        EntityManagerFactory first = JpaUtil.getEntityManagerFactory();

        JpaUtil.close();

        EntityManagerFactory second = JpaUtil.getEntityManagerFactory();

        assertNotSame(first, second);
        assertTrue(second.isOpen());
    }

    @Test
    void shouldCreateJpaPropertiesWithDatabaseUrl() {
        Map<String, Object> properties =
                JpaUtil.createJpaProperties(
                        "testuser",
                        "testpassword",
                        "jdbc:mysql://localhost:3306/testdb");

        assertEquals(
                "testuser",
                properties.get("jakarta.persistence.jdbc.user"));

        assertEquals(
                "testpassword",
                properties.get("jakarta.persistence.jdbc.password"));

        assertEquals(
                "jdbc:mysql://localhost:3306/testdb",
                properties.get("jakarta.persistence.jdbc.url"));
    }

    @Test
    void shouldCreateJpaPropertiesWithoutDatabaseUrl() {
        Map<String, Object> properties =
                JpaUtil.createJpaProperties(
                        "testuser",
                        "testpassword",
                        null);

        assertFalse(
                properties.containsKey("jakarta.persistence.jdbc.url"));
    }

    @Test
    void shouldThrowExceptionWhenDatabaseCredentialsAreMissing() {
        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> JpaUtil.createJpaProperties("", "", null));

        assertEquals(
                "Database environment variables are missing.",
                exception.getMessage());
    }

    @Test
    void shouldDetectNullUsername() {
        assertTrue(
                JpaUtil.credentialsAreMissing(null, "testpassword"));
    }

    @Test
    void shouldDetectNullPassword() {
        assertTrue(
                JpaUtil.credentialsAreMissing("testuser", null));
    }

    private void restoreProperty(String key, String previousValue) {
        if (previousValue == null) {
            System.clearProperty(key);
        } else {
            System.setProperty(key, previousValue);
        }
    }
    
    @Test
    void shouldDetectBlankUsername() {
        assertTrue(
                JpaUtil.credentialsAreMissing("", "testpassword"));
    }

    @Test
    void shouldDetectBlankPassword() {
        assertTrue(
                JpaUtil.credentialsAreMissing("testuser", ""));
    }
}
