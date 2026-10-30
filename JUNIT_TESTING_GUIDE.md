# Fynora JUnit Test Guide

Unit tests have been added for the service-layer logic. Tests use JUnit 5 and Mockito; they mock repositories/service discovery so they do not require a running PostgreSQL database or running microservices.

## Test classes and planned test count

| Module | Test class | Test methods |
|---|---|---:|
| Authentication Service | `com.service.JwtServiceTest` | 3 |
| Category Service | `com.service.CategoryServiceTest` | 2 |
| Expense Service | `com.service.ExpenseServiceTest` | 6 |
| Budget Service | `com.service.BudgetServiceTest` | 6 |
| Report Service | `com.service.ReportServiceTest` | 3 |
| **Total** | **5 test classes** | **20** |

The 20 is the number of test methods included, **not a claim that 20 passed**. This environment could not download Maven 3.9.16 from Maven Central, so the test suite could not be executed here. Run the tests locally to get the authoritative pass/fail counts.

## Run As JUnit in Eclipse / Spring Tool Suite

1. Extract the ZIP and import the `SOAPROJECT-main` folder as existing Maven projects.
2. For each module, right-click its `src/test/java` folder or a `*Test.java` class.
3. Select **Run As → JUnit Test**.
4. In the JUnit view, record **Runs**, **Failures**, and **Errors**. If all 20 tests pass, the summary should show 20 runs, 0 failures, and 0 errors.
5. If Eclipse says dependencies are missing, right-click each module → **Maven → Update Project**, then run the tests again. Ensure JDK 21 is selected.

## Run from a terminal

From each module folder, run:

- Windows: `mvnw.cmd test`
- macOS/Linux: `./mvnw test`

Example from the project root on Windows:

```bat
cd authenticationservice && mvnw.cmd test
cd ..\categoryservice && mvnw.cmd test
cd ..\expenseservice && mvnw.cmd test
cd ..\budgetservice && mvnw.cmd test
cd ..\reportservice && mvnw.cmd test
```

Each module creates a test report under `target/surefire-reports/` after Maven completes successfully.
