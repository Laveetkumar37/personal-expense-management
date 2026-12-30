package it.unifi.ast.persistence;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.junit.jupiter.api.Assertions.assertEquals;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.assertFalse;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;

import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import org.junit.jupiter.api.BeforeEach;

class JpaUtilTest {
    @BeforeEach
    void resetJpaUtil() {
        JpaUtil.close();
    }

    @Test
    void shouldCreateEntityManagerFactoryWhenCredentialsAreProvided() {
        System.setProperty("DB_USER", "testuser");
        System.setProperty("DB_PASSWORD", "testpassword");
        System.setProperty("DB_URL", "jdbc:mysql://localhost:3306/testdb");

        EntityManagerFactory factory = mock(EntityManagerFactory.class);
        when(factory.isOpen()).thenReturn(true);
        try (MockedStatic<Persistence> persistenceMock = mockStatic(Persistence.class)) {

            persistenceMock.when(
                    () -> Persistence.createEntityManagerFactory(org.mockito.ArgumentMatchers.eq("personal-expense-pu"),
                            org.mockito.ArgumentMatchers.anyMap()))
                    .thenReturn(factory);

            EntityManagerFactory result = JpaUtil.getEntityManagerFactory();

            assertSame(factory, result);

            persistenceMock.verify(() -> Persistence.createEntityManagerFactory(
                    org.mockito.ArgumentMatchers.eq("personal-expense-pu"), org.mockito.ArgumentMatchers.anyMap()));
        } finally {
            JpaUtil.close();
            System.clearProperty("DB_USER");
            System.clearProperty("DB_PASSWORD");
            System.clearProperty("DB_URL");
        }
    }

    @Test
    void shouldThrowExceptionWhenDatabaseCredentialsAreMissing() {
        System.setProperty("DB_USER", "");
        System.setProperty("DB_PASSWORD", "");
        try {
            IllegalStateException exception = org.junit.jupiter.api.Assertions.assertThrows(IllegalStateException.class,
                    JpaUtil::getEntityManagerFactory);

            assertEquals("Database environment variables are missing.", exception.getMessage());
        } finally {
            System.clearProperty("DB_USER");
            System.clearProperty("DB_PASSWORD");
        }
    }

    @Test
    void shouldReturnCachedEntityManagerFactory() {
        System.setProperty("DB_USER", "testuser");
        System.setProperty("DB_PASSWORD", "testpassword");

        EntityManagerFactory factory = mock(EntityManagerFactory.class);
        when(factory.isOpen()).thenReturn(true);

        try (MockedStatic<Persistence> persistenceMock = mockStatic(Persistence.class)) {

            persistenceMock.when(
                    () -> Persistence.createEntityManagerFactory(org.mockito.ArgumentMatchers.eq("personal-expense-pu"),
                            org.mockito.ArgumentMatchers.anyMap()))
                    .thenReturn(factory);

            EntityManagerFactory first = JpaUtil.getEntityManagerFactory();
            EntityManagerFactory second = JpaUtil.getEntityManagerFactory();

            assertSame(factory, first);
            assertSame(first, second);

            persistenceMock.verify(
                    () -> Persistence.createEntityManagerFactory(org.mockito.ArgumentMatchers.eq("personal-expense-pu"),
                            org.mockito.ArgumentMatchers.anyMap()),
                    org.mockito.Mockito.times(1));
        } finally {
            JpaUtil.close();
            System.clearProperty("DB_USER");
            System.clearProperty("DB_PASSWORD");
        }
    }

    @Test
    void shouldCreateEntityManagerFactoryWithoutDatabaseUrl() {
        System.setProperty("DB_USER", "testuser");
        System.setProperty("DB_PASSWORD", "testpassword");
        System.clearProperty("DB_URL");

        EntityManagerFactory factory = mock(EntityManagerFactory.class);
        when(factory.isOpen()).thenReturn(true);

        try (MockedStatic<Persistence> persistenceMock = mockStatic(Persistence.class)) {

            persistenceMock.when(
                    () -> Persistence.createEntityManagerFactory(org.mockito.ArgumentMatchers.eq("personal-expense-pu"),
                            org.mockito.ArgumentMatchers.anyMap()))
                    .thenAnswer(invocation -> {
                        Map<String, Object> properties = invocation.getArgument(1);

                        assertFalse(properties.containsKey("jakarta.persistence.jdbc.url"));

                        return factory;
                    });

            EntityManagerFactory result = JpaUtil.getEntityManagerFactory();

            assertSame(factory, result);
        } finally {
            JpaUtil.close();
            System.clearProperty("DB_USER");
            System.clearProperty("DB_PASSWORD");
            System.clearProperty("DB_URL");
        }
    }

    @Test
    void shouldCloseEntityManagerFactoryWhenOpen() {
        System.setProperty("DB_USER", "testuser");
        System.setProperty("DB_PASSWORD", "testpassword");

        EntityManagerFactory factory = mock(EntityManagerFactory.class);
        when(factory.isOpen()).thenReturn(true);

        try (MockedStatic<Persistence> persistenceMock = mockStatic(Persistence.class)) {

            persistenceMock.when(
                    () -> Persistence.createEntityManagerFactory(org.mockito.ArgumentMatchers.eq("personal-expense-pu"),
                            org.mockito.ArgumentMatchers.anyMap()))
                    .thenReturn(factory);

            JpaUtil.getEntityManagerFactory();

            JpaUtil.close();

            verify(factory).close();
        } finally {
            JpaUtil.close();
            System.clearProperty("DB_USER");
            System.clearProperty("DB_PASSWORD");
        }
    }

    @Test
    void shouldNotCloseEntityManagerFactoryWhenAlreadyClosed() {
        System.setProperty("DB_USER", "testuser");
        System.setProperty("DB_PASSWORD", "testpassword");

        EntityManagerFactory factory = mock(EntityManagerFactory.class);
        when(factory.isOpen()).thenReturn(false);

        try (MockedStatic<Persistence> persistenceMock = mockStatic(Persistence.class)) {

            persistenceMock.when(
                    () -> Persistence.createEntityManagerFactory(org.mockito.ArgumentMatchers.eq("personal-expense-pu"),
                            org.mockito.ArgumentMatchers.anyMap()))
                    .thenReturn(factory);

            JpaUtil.getEntityManagerFactory();

            JpaUtil.close();

            verify(factory, org.mockito.Mockito.never()).close();
        } finally {
            JpaUtil.close();
            System.clearProperty("DB_USER");
            System.clearProperty("DB_PASSWORD");
        }
    }

    @Test
    void shouldThrowExceptionWhenPasswordIsMissing() {
        System.setProperty("DB_USER", "testuser");
        System.setProperty("DB_PASSWORD", "");

        try {
            IllegalStateException exception = org.junit.jupiter.api.Assertions.assertThrows(IllegalStateException.class,
                    JpaUtil::getEntityManagerFactory);

            assertEquals("Database environment variables are missing.", exception.getMessage());
        } finally {
            System.clearProperty("DB_USER");
            System.clearProperty("DB_PASSWORD");
        }
    }

    @Test
    void shouldThrowExceptionWhenUsernameIsNull() {

        System.setProperty("DB_USER", "");
        System.setProperty("DB_PASSWORD", "testpassword");

        try {
            IllegalStateException exception = org.junit.jupiter.api.Assertions.assertThrows(IllegalStateException.class,
                    JpaUtil::getEntityManagerFactory);

            assertEquals("Database environment variables are missing.", exception.getMessage());

        } finally {
            System.clearProperty("DB_USER");
            System.clearProperty("DB_PASSWORD");
        }
    }

    @Test
    void shouldThrowExceptionWhenPasswordIsNull() {

        System.setProperty("DB_USER", "testuser");
        System.setProperty("DB_PASSWORD", "");

        try {
            IllegalStateException exception = org.junit.jupiter.api.Assertions.assertThrows(IllegalStateException.class,
                    JpaUtil::getEntityManagerFactory);

            assertEquals("Database environment variables are missing.", exception.getMessage());

        } finally {
            System.clearProperty("DB_USER");
            System.clearProperty("DB_PASSWORD");
        }
    }
    
    @Test
    void shouldDetectNullUsername() {
        assertEquals(true, JpaUtil.credentialsAreMissing(null, "testpassword"));
    }
    
    @Test
    void shouldDetectNullPassword() {
        assertEquals(true,
                JpaUtil.credentialsAreMissing("testuser", null));
    }
}