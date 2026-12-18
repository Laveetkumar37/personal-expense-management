
package it.unifi.ast.config;

import com.google.inject.AbstractModule;

import it.unifi.ast.repository.ExpenseRepository;
import it.unifi.ast.repository.BudgetRepository;
import it.unifi.ast.repository.impl.JpaExpenseRepository;
import it.unifi.ast.repository.impl.JpaBudgetRepository;

public class AppModule extends AbstractModule {

    @Override
    protected void configure() {

        bind(ExpenseRepository.class)
            .to(JpaExpenseRepository.class);

        bind(BudgetRepository.class)
            .to(JpaBudgetRepository.class);
    }
}
