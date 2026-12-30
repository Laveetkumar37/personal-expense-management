package it.unifi.ast.repository.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.concurrent.atomic.AtomicInteger;

import org.junit.jupiter.api.Test;

class ExpenseTransactionRollbackTest {

    @Test
    void shouldExecuteRollbackWhenTransactionIsActive() {
        AtomicInteger counter = new AtomicInteger(0);

        ExpenseTransactionRollback.rollbackIfActive(
                true,
                counter::incrementAndGet
        );

        assertEquals(1, counter.get());
    }

    @Test
    void shouldNotExecuteRollbackWhenTransactionIsInactive() {
        AtomicInteger counter = new AtomicInteger(0);

        ExpenseTransactionRollback.rollbackIfActive(
                false,
                counter::incrementAndGet
        );

        assertEquals(0, counter.get());
    }
}