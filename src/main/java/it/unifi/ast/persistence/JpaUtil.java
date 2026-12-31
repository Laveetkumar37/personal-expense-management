
package it.unifi.ast.persistence;

import java.util.HashMap;
import java.util.Map;

import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;

public final class JpaUtil {

    private static EntityManagerFactory entityManagerFactory;

    private JpaUtil() {
    }

    public static synchronized EntityManagerFactory getEntityManagerFactory() {

        if (entityManagerFactory == null) {

            String username =
                    System.getProperty("DB_USER", System.getenv("DB_USER"));

            String password =
                    System.getProperty("DB_PASSWORD", System.getenv("DB_PASSWORD"));

            String databaseUrl = System.getProperty("DB_URL");

            Map<String, Object> properties =
                    createJpaProperties(username, password, databaseUrl);

            entityManagerFactory =
                    Persistence.createEntityManagerFactory(
                            "personal-expense-pu", properties);
        }

        return entityManagerFactory;
    }

    static Map<String, Object> createJpaProperties(
            String username,
            String password,
            String databaseUrl) {

        if (credentialsAreMissing(username, password)) {
            throw new IllegalStateException(
                    "Database environment variables are missing.");
        }

        Map<String, Object> properties = new HashMap<>();

        properties.put("jakarta.persistence.jdbc.user", username);
        properties.put("jakarta.persistence.jdbc.password", password);

        if (databaseUrl != null) {
            properties.put("jakarta.persistence.jdbc.url", databaseUrl);
        }

        return properties;
    }

    static boolean credentialsAreMissing(
            String username, String password) {

        return username == null || username.isBlank()
                || password == null || password.isBlank();
    }

    public static synchronized void close() {

        if (entityManagerFactory != null) {

            if (entityManagerFactory.isOpen()) {
                entityManagerFactory.close();
            }

            entityManagerFactory = null;
        }
    }
}
