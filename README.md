# Personal Expense and Budget Management System

[![Build](https://github.com/Laveetkumar37/personal-expense-management/actions/workflows/build.yml/badge.svg?branch=master)](https://github.com/Laveetkumar37/personal-expense-management/actions/workflows/build.yml)

[![Coverage](https://coveralls.io/repos/github/Laveetkumar37/personal-expense-management/badge.svg?branch=master)](https://coveralls.io/github/Laveetkumar37/personal-expense-management?branch=master)

[![Quality Gate](https://sonarcloud.io/api/project_badges/measure?project=Laveetkumar37_personal-expense-management&metric=alert_status)](https://sonarcloud.io/summary/new_code?id=Laveetkumar37_personal-expense-management)

A Java desktop application for managing personal expenses and monthly budgets, developed as a 6-credit project for the **Automated Software Testing** course at the University of Florence, Academic Year 2025–2026.

## Features
- Record and manage personal expenses.
- Organize expenses by category.
- Create and manage monthly budgets.
- Calculate spending and remaining budget.
- View dashboard summaries and recent expenses.
- Store application data using JPA/Hibernate and MySQL.
- Graphical user interface developed with Java Swing.

## Technologies
- Java 17
- Java Swing
- Maven
- JPA / Hibernate
- MySQL
- Docker and Testcontainers
- Google Guice
- JUnit 5
- Mockito
- AssertJ
- Cucumber (BDD)
- JaCoCo
- PIT Mutation Testing
- SonarCloud
- Coveralls
- GitHub Actions

## Requirements
- JDK 17
- Maven
- Docker Desktop
- MySQL database for application execution

## Configuration
Configure the following environment variables for the application:

| Variable | Description |
|---|---|
| `DB_USER` | MySQL username |
| `DB_PASSWORD` | MySQL password |
| `DB_URL` | JDBC database connection URL |

Example:

```text
DB_USER=your_username
DB_PASSWORD=your_password
DB_URL=jdbc:mysql://localhost:3306/your_database
```

Never commit real database credentials or access tokens to the repository.

## Build and Test
Run the complete Maven verification:

```bash
mvn clean verify
```

Generate the JaCoCo coverage report:

```bash
mvn jacoco:report
```

Run PIT mutation testing:

```bash
mvn clean test-compile org.pitest:pitest-maven:mutationCoverage
```

## Testing
The project includes:

- Unit testing with JUnit 5.
- Integration testing with Testcontainers and MySQL.
- GUI testing with AssertJ.
- Behaviour-driven testing with Cucumber.
- Mutation testing with PIT.
- Code coverage analysis with JaCoCo and Coveralls.
- Static code analysis with SonarCloud.

## Architecture
The application follows a modular MVC-based structure:

- **Expense module:** Expense management.
- **Budget module:** Budget management and calculations.
- **Dashboard module:** Expense summaries and budget information.
- **Persistence layer:** JPA/Hibernate repositories.
- **Dependency injection:** Google Guice.

## Repository
GitHub: https://github.com/Laveetkumar37/personal-expense-management
Developed for the Automated Software Testing course at the University of Florence.
