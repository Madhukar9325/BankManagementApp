# Bank Management App

Banking backend built with Java 17, Spring Boot, Spring Data JPA, Hibernate and MySQL.

## Run
1. Create/point MySQL at `localhost:3306` and set credentials in `src/main/resources/application.properties` (database `BankDB` is created automatically).
2. `mvn spring-boot:run`

## REST API
| Method | URL | Purpose |
|---|---|---|
| POST | `/api/customers` | create customer `{name,email,phone}` |
| GET | `/api/customers/{id}` | customer details |
| GET | `/api/customers/{id}/accounts` | accounts of a customer |
| POST | `/api/accounts` | open account `{customerId, initialDeposit}` |
| GET | `/api/accounts` , `/api/accounts/{no}` | account details |
| GET | `/api/accounts/{no}/balance` | balance inquiry |
| POST | `/api/accounts/{no}/deposit` | `{amount}` |
| POST | `/api/accounts/{no}/withdraw` | `{amount}` |
| GET | `/api/accounts/{no}/transactions?page=0&size=10` | transaction history (newest first) |
| DELETE | `/api/accounts/{no}` | close account (balance must be zero) |

Errors return JSON: 400 validation/invalid, 404 not found, 422 insufficient balance, 409 duplicate/concurrent update.
