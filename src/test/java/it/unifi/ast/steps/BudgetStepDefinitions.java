
package it.unifi.ast.steps;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;

import it.unifi.ast.model.Budget;
import it.unifi.ast.model.Expense;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.When;
import io.cucumber.java.en.Then;

import static org.junit.jupiter.api.Assertions.*;

public class BudgetStepDefinitions {

    private BigDecimal amount;
    private String category;
    private YearMonth month;

    private Budget budget;
    private IllegalArgumentException exception;

    private List<Expense> expenses;
    private BigDecimal spentAmount;
    private BigDecimal remainingAmount;
    
    @Given("I have a budget amount of {double}")
    public void i_have_a_budget_amount_of(double amount) {
        this.amount = BigDecimal.valueOf(amount);
    }

    @Given("the budget category is {string}")
    public void the_budget_category_is(String category) {
        this.category = category;
    }

    @Given("the budget month is {string}")
    public void the_budget_month_is(String month) {
        this.month = YearMonth.parse(month);
    }

    @When("I create the budget")
    public void i_create_the_budget() {
        try {
            budget = new Budget(amount, category, month);
        } catch (IllegalArgumentException ex) {
            exception = ex;
        }
    }

    @Then("the budget should be created successfully")
    public void the_budget_should_be_created_successfully() {
        assertNotNull(budget);
        assertNull(exception);
    }

    @Then("the budget amount should be {double}")
    public void the_budget_amount_should_be(double expectedAmount) {
        assertNotNull(budget);
        assertEquals(0, budget.getAmount().compareTo(
                BigDecimal.valueOf(expectedAmount)));
    }

    @Then("the budget should be rejected")
    public void the_budget_should_be_rejected() {
        assertNull(budget);
        assertNotNull(exception);
    }

    // Budget calculation scenarios

    @Given("I have a budget of {double} for category {string} in month {string}")
    public void i_have_a_budget_for_category_in_month(
            double amount, String category, String month) {

        this.budget = new Budget(
                BigDecimal.valueOf(amount),
                category,
                YearMonth.parse(month)
        );

        this.expenses = new ArrayList<>();
    }

    @Given("I record an expense of {double} for category {string} on {string}")
    public void i_record_an_expense_for_category_on(
            double amount, String category, String date) {

        Expense expense = new Expense(
                BigDecimal.valueOf(amount),
                "BDD test expense",
                LocalDate.parse(date),
                category
        );

        expenses.add(expense);
    }

    @When("I calculate the spent amount for the budget")
    public void i_calculate_the_spent_amount_for_the_budget() {
        spentAmount = budget.calculateSpent(expenses);
    }

    @Then("the total spent amount should be {double}")
    public void the_total_spent_amount_should_be(double expectedAmount) {
        assertNotNull(spentAmount);

        assertEquals(0, spentAmount.compareTo(
                BigDecimal.valueOf(expectedAmount)));
    }
    
    
    @When("I calculate the remaining amount for the budget")
    public void i_calculate_the_remaining_amount_for_the_budget() {
        remainingAmount = budget.calculateRemaining(expenses);
    }

    @Then("the remaining budget amount should be {double}")
    public void the_remaining_budget_amount_should_be(double expectedAmount) {
        assertNotNull(remainingAmount);

        assertEquals(0, remainingAmount.compareTo(
                BigDecimal.valueOf(expectedAmount)));
    }
}
