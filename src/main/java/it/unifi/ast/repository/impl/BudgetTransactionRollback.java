package it.unifi.ast.repository.impl;

public class BudgetTransactionRollback {

    private BudgetTransactionRollback() {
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