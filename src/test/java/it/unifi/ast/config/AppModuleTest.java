
package it.unifi.ast.config;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

import com.google.inject.Guice;
import com.google.inject.Injector;

import it.unifi.ast.repository.ExpenseRepository;
import it.unifi.ast.repository.BudgetRepository;
import it.unifi.ast.repository.impl.JpaExpenseRepository;
import it.unifi.ast.repository.impl.JpaBudgetRepository;
import it.unifi.ast.service.ExpenseService;
import it.unifi.ast.service.BudgetService;

class AppModuleTest {

    private Injector createInjector() {
        return Guice.createInjector(new AppModule());
    }

    @Test
    void shouldProvideJpaExpenseRepository() {
        Injector injector = createInjector();

        ExpenseRepository repository =
                injector.getInstance(ExpenseRepository.class);

        assertThat(repository).isInstanceOf(JpaExpenseRepository.class);
    }

    @Test
    void shouldProvideJpaBudgetRepository() {
        Injector injector = createInjector();

        BudgetRepository repository =
                injector.getInstance(BudgetRepository.class);

        assertThat(repository).isInstanceOf(JpaBudgetRepository.class);
    }

    @Test
    void shouldCreateExpenseService() {
        Injector injector = createInjector();

        ExpenseService service =
                injector.getInstance(ExpenseService.class);

        assertThat(service).isNotNull();
    }

    @Test
    void shouldCreateBudgetService() {
        Injector injector = createInjector();

        BudgetService service =
                injector.getInstance(BudgetService.class);

        assertThat(service).isNotNull();
    }
}
