
package it.unifi.ast.service;

import java.util.List;
import java.util.Optional;
import com.google.inject.Inject;
import it.unifi.ast.model.Expense;
import it.unifi.ast.repository.ExpenseRepository;

public class ExpenseService {

    private final ExpenseRepository expenseRepository;

    // Constructor injection
    @Inject
    public ExpenseService(ExpenseRepository expenseRepository) {
        if (expenseRepository == null) {
            throw new IllegalArgumentException(
                "ExpenseRepository cannot be null"
            );
        }

        this.expenseRepository = expenseRepository;
    }

    // Add a new expense
    public Expense addExpense(Expense expense) {
        if (expense == null) {
            throw new IllegalArgumentException(
                "Expense cannot be null"
            );
        }

        return expenseRepository.save(expense);
    }

    // Retrieve all expenses
    public List<Expense> getAllExpenses() {
        return expenseRepository.findAll();
    }

    // Retrieve an expense by ID
    public Optional<Expense> getExpenseById(Long id) {
        if (id == null) {
            throw new IllegalArgumentException(
                "Expense ID cannot be null"
            );
        }

        return expenseRepository.findById(id);
    }

    // Delete an expense by ID
    public boolean deleteExpense(Long id) {
        if (id == null) {
            throw new IllegalArgumentException(
                "Expense ID cannot be null"
            );
        }

        return expenseRepository.deleteById(id);
    }
}
