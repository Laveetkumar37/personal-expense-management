
Feature: Budget Management
  As a user
  I want to create monthly budgets
  So that I can control my spending

  Scenario: Successfully create a valid budget
    Given I have a budget amount of 300.00
    And the budget category is "Food"
    And the budget month is "2026-11"
    When I create the budget
    Then the budget should be created successfully
    And the budget amount should be 300.00

  Scenario: Reject a budget with a negative amount
    Given I have a budget amount of -50.00
    And the budget category is "Food"
    And the budget month is "2026-11"
    When I create the budget
    Then the budget should be rejected

  Scenario: Reject a budget with a zero amount
    Given I have a budget amount of 0.00
    And the budget category is "Transport"
    And the budget month is "2026-11"
    When I create the budget
    Then the budget should be rejected

  Scenario: Calculate total expenses for a budget category and month
    Given I have a budget of 300.00 for category "Food" in month "2026-11"
    And I record an expense of 15.50 for category "Food" on "2026-11-05"
    And I record an expense of 20.00 for category "Food" on "2026-11-12"
    And I record an expense of 10.00 for category "Transport" on "2026-11-15"
    When I calculate the spent amount for the budget
    Then the total spent amount should be 35.50

  Scenario: Calculate the remaining budget
    Given I have a budget of 300.00 for category "Food" in month "2026-11"
    And I record an expense of 15.50 for category "Food" on "2026-11-05"
    And I record an expense of 20.00 for category "Food" on "2026-11-12"
    And I record an expense of 10.00 for category "Transport" on "2026-11-15"
    When I calculate the remaining amount for the budget
    Then the remaining budget amount should be 264.50

  Scenario: Calculate remaining budget when no expenses are recorded
    Given I have a budget of 300.00 for category "Food" in month "2026-11"
    When I calculate the remaining amount for the budget
    Then the remaining budget amount should be 300.00

  Scenario: Calculate negative remaining budget when expenses exceed budget
    Given I have a budget of 300.00 for category "Food" in month "2026-11"
    And I record an expense of 180.00 for category "Food" on "2026-11-05"
    And I record an expense of 150.00 for category "Food" on "2026-11-12"
    When I calculate the remaining amount for the budget
    Then the remaining budget amount should be -30.00

  Scenario: Exclude expenses from a different month
    Given I have a budget of 300.00 for category "Food" in month "2026-11"
    And I record an expense of 50.00 for category "Food" on "2026-11-05"
    And I record an expense of 100.00 for category "Food" on "2026-12-05"
    When I calculate the spent amount for the budget
    Then the total spent amount should be 50.00