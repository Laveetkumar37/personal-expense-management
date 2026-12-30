package it.unifi.ast.repository.impl;

public class ExpenseTransactionRollback {

    private ExpenseTransactionRollback() {
        // Utility class
    }

    public static void rollbackIfActive(
            boolean active,
            Runnable rollbackAction) {

        if (active) {
            rollbackAction.run();
        }
    }
}