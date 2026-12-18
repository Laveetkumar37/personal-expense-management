
package it.unifi.ast.repository;

import java.util.List;
import java.util.Optional;

import it.unifi.ast.model.Budget;

public interface BudgetRepository {

    Budget save(Budget budget);

    List<Budget> findAll();

    Optional<Budget> findById(Long id);

    boolean deleteById(Long id);
}
