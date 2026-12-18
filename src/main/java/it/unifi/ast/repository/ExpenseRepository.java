package it.unifi.ast.repository;

import java.util.List;
import java.util.Optional;

import it.unifi.ast.model.Expense;

public interface ExpenseRepository {

    Expense save(Expense expense);

    List<Expense> findAll();

    Optional<Expense> findById(Long id);

    boolean deleteById(Long id);
}