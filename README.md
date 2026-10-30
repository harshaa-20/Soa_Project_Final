# Fynora — Corporate Financial Expense Analytics & Budget Reconciliation System

Fynora is a Spring Boot microservices project for expense categorization, budget management, and financial reporting.

## Components

| Component | Port | Eureka name |
|---|---:|---|
| Eureka Server | 9000 | eurekaserver |
| API Gateway | 8000 | gateway |
| Authentication Service | 8081 | authenticationservice |
| Expense Service | 8084 | expenseservice |
| Category Service | 8085 | categoryservice |
| Budget Service | 8086 | budgetservice |
| Report Service | 8087 | reportservice |

This project has five business microservices and two infrastructure components. There is no Account Service.

## Prerequisites

- JDK 21
- Maven installed and available as `mvn` in Command Prompt
- PostgreSQL running locally
- A PostgreSQL database named `SOAPROJECT`

## Database configuration

Database configuration uses environment variables. Defaults are username `postgres` and password `postgres`. If your PostgreSQL password is different, set `DB_PASSWORD` before launching services or edit `start-all.bat`. Do not commit real credentials.

The Authentication Service and Gateway must use the same `JWT_SECRET`. A development fallback is provided so the project can start locally, but replace it with a unique long random secret before sharing or deploying the project.

## Run on Windows

1. Start PostgreSQL.
2. Create the database if needed: `CREATE DATABASE "SOAPROJECT";`
3. Extract this ZIP.
4. Open `start-all.bat`, ensure `DB_USERNAME` and `DB_PASSWORD` match your PostgreSQL settings, and run it.
5. Wait for the services to finish starting. Check each terminal for errors.
6. Open `http://localhost:9000` and confirm that service instances register.

You can also import each of the seven component folders into Spring Tools using **File → Import → Maven → Existing Maven Projects**.

## Authentication and Gateway

Signup and login are public through the Gateway:

- `POST http://localhost:8000/gateway/auth/signup`
- `POST http://localhost:8000/gateway/auth/login`

After login, send `Authorization: Bearer <token>` to protected Gateway endpoints. The Gateway validates the JWT signature and expiration before forwarding protected requests. The Authentication Service also validates JWTs on its protected endpoints. Business service endpoints are intended to be accessed through the Gateway; for production, also secure each business service directly or restrict network access so the Gateway cannot be bypassed.

## Main Gateway routes

- `GET/POST /gateway/categories`
- `PUT/DELETE /gateway/categories/{categoryId}`
- `POST /gateway/expenses`
- `GET /gateway/expenses/{userId}`
- `DELETE /gateway/expenses/{expenseId}`
- `POST /gateway/budgets`
- `GET /gateway/budgets/{userId}`
- `PUT/DELETE /gateway/budgets/{budgetId}`
- `GET /gateway/reports/monthly/{userId}`
- `GET /gateway/reports/yearly/{userId}`
- `GET /gateway/reports/summary/{userId}`

Protected routes require a valid Bearer token.

## Tests

Five basic unit tests have been added: JWT token generation/validation, tampered token rejection, expired token rejection, category creation/default status, and duplicate category rejection. Run `run-tests.bat` from Windows with Maven installed. The tests were added but could not be executed in the preparation environment because Maven could not be downloaded there.
