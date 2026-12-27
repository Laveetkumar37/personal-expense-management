package it.unifi.ast.persistence;

import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import org.junit.jupiter.api.Test;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Query;

import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;

class JpaConnectionCheckTest {

    @Test
    void shouldConnectAndExecuteQuerySuccessfully() {
        EntityManagerFactory factory = mock(EntityManagerFactory.class);
        EntityManager entityManager = mock(EntityManager.class);
        Query query = mock(Query.class);

        when(factory.createEntityManager()).thenReturn(entityManager);
        when(entityManager.createNativeQuery("SELECT 1")).thenReturn(query);
        when(query.getSingleResult()).thenReturn(1);
        when(entityManager.isOpen()).thenReturn(true);

        try (MockedStatic<JpaUtil> mockedJpaUtil = mockStatic(JpaUtil.class)) {

            mockedJpaUtil.when(JpaUtil::getEntityManagerFactory)
                    .thenReturn(factory);

            JpaConnectionCheck.main(new String[] {});

            verify(factory).createEntityManager();
            verify(entityManager).createNativeQuery("SELECT 1");
            verify(query).getSingleResult();
            verify(entityManager).close();

            mockedJpaUtil.verify(JpaUtil::close);
        }
    }
    @Test
    void shouldHandleDatabaseConnectionFailure() {
        try (MockedStatic<JpaUtil> mockedJpaUtil = mockStatic(JpaUtil.class)) {

            mockedJpaUtil.when(JpaUtil::getEntityManagerFactory)
                    .thenThrow(new RuntimeException("Database unavailable"));

            JpaConnectionCheck.main(new String[] {});

            mockedJpaUtil.verify(JpaUtil::getEntityManagerFactory);
            mockedJpaUtil.verify(JpaUtil::close);
        }
    }
    @Test
    void shouldHandleQueryExecutionFailure() {
        EntityManagerFactory factory = mock(EntityManagerFactory.class);
        EntityManager entityManager = mock(EntityManager.class);
        Query query = mock(Query.class);

        when(factory.createEntityManager()).thenReturn(entityManager);
        when(entityManager.createNativeQuery("SELECT 1")).thenReturn(query);
        when(entityManager.isOpen()).thenReturn(true);

        when(query.getSingleResult())
                .thenThrow(new RuntimeException("Query failed"));

        try (MockedStatic<JpaUtil> mockedJpaUtil = mockStatic(JpaUtil.class)) {

            mockedJpaUtil.when(JpaUtil::getEntityManagerFactory)
                    .thenReturn(factory);

            JpaConnectionCheck.main(new String[] {});

            verify(entityManager).close();
            mockedJpaUtil.verify(JpaUtil::close);
        }
    }
    @Test
    void shouldNotCloseEntityManagerWhenAlreadyClosed() {
        EntityManagerFactory factory = mock(EntityManagerFactory.class);
        EntityManager entityManager = mock(EntityManager.class);
        Query query = mock(Query.class);

        when(factory.createEntityManager()).thenReturn(entityManager);
        when(entityManager.createNativeQuery("SELECT 1")).thenReturn(query);
        when(query.getSingleResult()).thenReturn(1);
        when(entityManager.isOpen()).thenReturn(false);

        try (MockedStatic<JpaUtil> mockedJpaUtil = mockStatic(JpaUtil.class)) {

            mockedJpaUtil.when(JpaUtil::getEntityManagerFactory)
                    .thenReturn(factory);

            JpaConnectionCheck.main(new String[] {});

            verify(entityManager, never()).close();
            mockedJpaUtil.verify(JpaUtil::close);
        }
    }
    @Test
    void shouldInstantiateJpaConnectionCheck() {
        JpaConnectionCheck connectionCheck = new JpaConnectionCheck();

        assertNotNull(connectionCheck);
    }
}