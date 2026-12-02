# SMARTBITE — PRODUCTION DEPLOYMENT GUIDE

---

## 1. Prerequisites

- **Java Development Kit (JDK):** Version 17, 21, or 25.
- **Build Tool:** Apache Maven 3.9+.
- **Database Engine:** Microsoft SQL Server 2019 / 2022 (Standard, Enterprise, or Developer/Express edition).
- **Network Port:** 8080 (or custom configured via `SERVER_PORT`).

---

## 2. Database Preparation

1. Open **Microsoft SQL Server Management Studio (SSMS)** or `sqlcmd`.
2. Connect to your SQL Server instance using `sa` or your administrator credentials.
3. Create the database:
   ```sql
   CREATE DATABASE smartbite_unified;
   ```
4. Verify SQL Server is listening on TCP/IP port 1433 and SQL Server Authentication is enabled (Mixed Mode).

---

## 3. Environment Variables Configuration

Copy `.env.example` to `.env` or set the following system environment variables:
```bash
export DB_HOST=localhost
export DB_PORT=1433
export DB_NAME=smartbite_unified
export DB_USERNAME=sa
export DB_PASSWORD=YourSecurePassword
export SERVER_PORT=8080
export SPRING_PROFILES_ACTIVE=prod
```

---

## 4. Build and Package

Run from the `smartbite` project directory:
```bash
mvn clean test package
```
This generates the standalone executable JAR in `target/smartbite-1.0.0.jar`.

---

## 5. Execution

Start the application:
```bash
java -jar target/smartbite-1.0.0.jar
```

Or using the Spring Boot Maven plugin during development:
```bash
mvn spring-boot:run
```

Flyway will automatically execute `V1__initial_schema.sql` and `V2__seed_data.sql`, creating the database tables and seeding standard demo roles, permissions, items, and settings.

Access the platform at:
```
http://localhost:8080
```
Log in using any of the accounts documented in `docs/DEMO_ACCOUNTS.md`.
