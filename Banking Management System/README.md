# Banking Transaction Management System

A production-grade, RESTful backend for a Core Banking System built with **Java 17, Spring Boot, Spring JDBC (JdbcTemplate), and MySQL**. This project simulates real-world banking operations with strict ACID compliance.

## Technologies
- **Language**: Java 17
- **Framework**: Spring Boot 3.x
- **Database**: MySQL 8.0
- **Data Access**: Spring JDBC (JdbcTemplate) - *No JPA/Hibernate*
- **Architecture**: Layered (Controller -> Service -> Repository)
- **Validation**: Strict business rules for balances and account status

## Setup Instructions

### 1. Database Setup
Ensure you have MySQL installed and running.
Create the database:
```sql
CREATE DATABASE banking_db;
```
Configure your credentials in `src/main/resources/application.properties` (default is `root`/`password`).

### 2. Run the Application
You can run the application via Maven or your IDE.
```bash
./mvnw spring-boot:run
```
The application runs on `http://localhost:8080`.
Tables will be automatically created on startup via `schema.sql`.

## API Endpoints & Usage

### 1. Create a Customer
**POST** `/api/customers`
```json
{
  "fullName": "John Doe",
  "email": "john.doe@example.com",
  "phone": "+1234567890"
}
```

### 2. Create an Account
**POST** `/api/accounts`
```json
{
  "customerId": 1,
  "accountNumber": "ACC10001",
  "accountType": "SAVINGS",
  "balance": 500.00
}
```

### 3. Deposit Money
**POST** `/api/transactions/deposit`
```json
{
  "accountId": 1,
  "amount": 1000.00
}
```

### 4. Withdraw Money
**POST** `/api/transactions/withdraw`
```json
{
  "accountId": 1,
  "amount": 200.00
}
```

### 5. Transfer Money
**POST** `/api/transactions/transfer`
```json
{
  "fromAccountId": 1,
  "toAccountId": 2,
  "amount": 300.00
}
```

### 6. Get Transaction History
**GET** `/api/transactions/account/1`

## Business Rules Implemented
- **Balance Validation**: Withdrawals and transfers fail if funds are insufficient.
- **Atomic Transactions**: Transfers are wrapped in `@Transactional`; if the credit fails, the debit is rolled back.
- **Account Status**: Operations on "BLOCKED" accounts are rejected.

## Project Structure
```
com.banking.system
├── controller      # REST API Endpoints
├── service         # Business Logic & Transaction Handling
├── repository      # Database Interactions (JdbcTemplate)
├── model           # Domain Objects
└── exception       # Global Error Handling
```
