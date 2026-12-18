
package it.unifi.ast.service;

import java.util.List;
import java.util.Optional;

import it.unifi.ast.model.Budget;
import it.unifi.ast.repository.BudgetRepository;
import com.google.inject.Inject;
public class BudgetService {

    private final BudgetRepository budgetRepository;

    // Constructor injection
    @Inject
    public BudgetService(BudgetRepository budgetRepository) {
        if (budgetRepository == null) {
            throw new IllegalArgumentException(
                "BudgetRepository cannot be null"
            );
        }

        this.budgetRepository = budgetRepository;
    }

    // Add a new budget
    public Budget addBudget(Budget budget) {
        if (budget == null) {
            throw new IllegalArgumentException(
                "Budget cannot be null"
            );
        }

        return budgetRepository.save(budget);
    }

    // Retrieve all budgets
    public List<Budget> getAllBudgets() {
        return budgetRepository.findAll();
    }

    // Retrieve a budget by ID
    public Optional<Budget> getBudgetById(Long id) {
        if (id == null) {
            throw new IllegalArgumentException(
                "Budget ID cannot be null"
            );
        }

        return budgetRepository.findById(id);
    }

    // Delete a budget by ID
    public boolean deleteBudget(Long id) {
        if (id == null) {
            throw new IllegalArgumentException(
                "Budget ID cannot be null"
            );
        }

        return budgetRepository.deleteById(id);
    }
}
