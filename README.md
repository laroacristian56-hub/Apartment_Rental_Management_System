# Apartment Rental Management System

A Java console application for managing apartment units, tenant leases, invoices, payments, maintenance requests, user accounts, and audit activity. The project uses Java 21, Maven, JDBC, and MySQL with a three-tier architecture. It was developed as a **Capstone 2 project**.

## Table of Contents

- [Features](#features)
- [Tech Stack](#tech-stack)
- [Architecture](#architecture)
- [Project Structure](#project-structure)
- [Database Design](#database-design)
- [Use Cases](#use-cases)
- [Getting Started](#getting-started)
- [Running the App](#running-the-app)
- [Sample Accounts](#sample-accounts)
- [Design Decisions](#design-decisions)
- [Troubleshooting](#troubleshooting)
- [Project Notes](#project-notes)

## Features

- Role-based sign-in for Admin, Staff, and Tenant accounts
- Salted PBKDF2 password hashing for newly created and updated account passwords
- One-time upgrade of existing plaintext passwords after a successful sign-in
- Admin tools for user accounts, rental units, leases, reports, and audit logs
- Staff tools for units, leases, invoices, payments, and maintenance requests
- Tenant tools for viewing lease and billing information and managing maintenance requests
- Unit availability tracking when a lease is created
- Invoice total calculation from rent, utilities, and late fees
- Invoice status recalculation when payments are recorded, edited, or deleted
- Property overview with active lease contracts and unpaid invoice details, including tenant and unit information
- Audit records for sign-ins, sign-outs, and manual notes
- Parameterized SQL queries through JDBC `PreparedStatement`
- Validated console input and reusable menu formatting

## Tech Stack

| Area | Technology |
|---|---|
| Language | Java 21 |
| Database | MySQL |
| Data access | JDBC (`PreparedStatement`, try-with-resources) |
| Password hashing | PBKDF2 with HMAC-SHA-256, implemented with the Java standard library |
| Build tool | Maven |
| IDE | IntelliJ IDEA |

## Architecture

The application follows a three-tier architecture:

```text
Console Views
    ↓ call
Services (validation and business rules)
    ↓ call
Repositories (JDBC and SQL)
    ↓
MySQL database
```

| Tier | Responsibility |
|---|---|
| View | Displays menus, reads input, and presents results |
| Service | Validates data and coordinates business operations |
| Repository | Runs parameterized SQL and maps database rows to models |

The `model` package contains Java objects for database records. The `config` package provides database connections. `App.java` constructs the repositories, services, and views and routes signed-in users to the menu for their role.

## Project Structure

```text
apartment_rental_management_system/
├── database/
│   └── apartment_db.sql
├── src/main/java/com/apartmentrentalsystem/main/
│   ├── App.java
│   ├── config/
│   │   └── Database.java
│   ├── model/
│   │   ├── AuditLog.java
│   │   ├── Invoice.java
│   │   ├── Lease.java
│   │   ├── MaintenanceRequest.java
│   │   ├── Payment.java
│   │   ├── Unit.java
│   │   └── User.java
│   ├── repository/
│   │   ├── AuditLogRepository.java
│   │   ├── AuditLogRepositoryImpl.java
│   │   ├── InvoiceRepository.java
│   │   ├── InvoiceRepositoryImpl.java
│   │   ├── LeaseRepository.java
│   │   ├── LeaseRepositoryImpl.java
│   │   ├── MaintenanceRequestRepository.java
│   │   ├── MaintenanceRequestRepositoryImpl.java
│   │   ├── PaymentRepository.java
│   │   ├── PaymentRepositoryImpl.java
│   │   ├── UnitRepository.java
│   │   ├── UnitRepositoryImpl.java
│   │   ├── UserRepository.java
│   │   └── UserRepositoryImpl.java
│   ├── service/
│   │   ├── AuditLogService.java / AuditLogServiceImpl.java
│   │   ├── InvoiceService.java / InvoiceServiceImpl.java
│   │   ├── LeaseService.java / LeaseServiceImpl.java
│   │   ├── MaintenanceRequestService.java / MaintenanceRequestServiceImpl.java
│   │   ├── PaymentService.java / PaymentServiceImpl.java
│   │   ├── UnitService.java / UnitServiceImpl.java
│   │   └── UserService.java / UserServiceImpl.java
│   └── view/
│       ├── AuditLogView.java
│       ├── ConsoleUi.java
│       ├── InputHelper.java
│       ├── InvoiceView.java
│       ├── LeaseView.java
│       ├── MaintenanceRequestView.java
│       ├── PaymentView.java
│       ├── TenantView.java
│       ├── UnitView.java
│       └── UserView.java
├── pom.xml
└── README.md
```

Each repository and service has an interface and an implementation. The view classes are the console presentation tier.

## Database Design

Database name: `apartment_db`. The schema script creates seven tables:

| Table | Purpose and main relationships |
|---|---|
| `users` | Admin, staff, and tenant accounts; unique email; stores the password hash |
| `units` | Rental homes, rent, floor, type, availability, and notes |
| `leases` | Links a tenant in `users` to a `units` row and stores contract dates, rent, deposit, and status |
| `invoices` | Billing records linked to leases |
| `payments` | Payments linked to invoices and the user who recorded them |
| `maintenance_requests` | Tenant repair requests linked to units and optionally assigned staff |
| `audit_logs` | Activity records optionally linked to a user |

Foreign keys enforce the relationships between records. The complete schema and starter account inserts are in `database/apartment_db.sql`.

## Use Cases

**Admin**

- Manage user accounts
- Manage rental units and pricing
- Create and manage leases
- Review property reports and audit activity

**Staff**

- Manage units and leases
- Manage invoices and payments
- Review and update maintenance requests

**Tenant**

- View lease and billing details
- Submit a maintenance request
- Review their maintenance requests

All users sign in through the application. The account role determines which menu is opened.

## Getting Started

### Prerequisites

- JDK 21
- MySQL running locally
- Maven
- IntelliJ IDEA or another Java IDE (optional)

### 1. Create the database

Run the schema in MySQL Workbench or from a terminal:

```bash
mysql -u root -p < database/apartment_db.sql
```

The script creates the `apartment_db` database, tables, and three starter accounts.

### 2. Configure the database connection

Open `src/main/java/com/apartmentrentalsystem/main/config/Database.java` and set the connection values for your MySQL setup:

```java
private static final String URL = "jdbc:mysql://localhost:3306/apartment_db";
private static final String USERNAME = "root";
private static final String PASSWORD = "";
```

Do not commit real database credentials to a public repository. This project currently keeps the settings in the Java source file, so replace the sample local values for your machine and keep private credentials out of shared commits.

### 3. Build the project

From the project root:

```bash
mvn compile
```

The Maven project targets Java 21 and downloads the MySQL Connector/J dependency as needed.

## Running the App

Open the project in an IDE, allow Maven to load dependencies, then run `src/main/java/com/apartmentrentalsystem/main/App.java`.

Make sure MySQL is running and `Database.java` has the correct connection details before starting the application. The project does not currently configure a Maven executable-JAR plugin, so running `java -jar` is not part of the documented setup.

## Sample Accounts

The SQL script inserts these starter accounts:

| Role | Email | Password |
|---|---|---|
| Admin | `admin@apartment.com` | `admin123` |
| Staff | `staff@apartment.com` | `staff123` |
| Tenant | `tenant@apartment.com` | `tenant123` |

The starter passwords are stored as PBKDF2 hashes in the SQL script. If you already created the database from an older version of the script, existing rows are not replaced by `INSERT IGNORE`; successful sign-in upgrades an existing plaintext password to a hash.

## Design Decisions

- **Three tiers:** Views, services, and repositories have separate responsibilities.
- **Interfaces and constructor injection:** `App` wires concrete implementations while higher layers depend on service or repository contracts.
- **Prepared statements:** User input is bound as SQL parameters rather than concatenated into query strings.
- **PBKDF2 password storage:** Each password uses a random salt and repeated HMAC-SHA-256 derivation. The database does not need the original password to verify a sign-in.
- **Legacy password migration:** A valid sign-in using an old plaintext password replaces it with a PBKDF2 hash.
- **Lease and unit consistency:** Creating a lease claims an available unit as occupied.
- **Payment and invoice consistency:** Payment changes recalculate the invoice status based on the total recorded payments.

## Troubleshooting

| Problem | What to check |
|---|---|
| `Access denied for user` | Check the MySQL username and password in `Database.java`. |
| `Unknown database 'apartment_db'` | Run `database/apartment_db.sql`. |
| Communications or connection error | Confirm MySQL is running on port 3306 and the JDBC URL is correct. |
| Login fails for a starter account | Check the email/password above and verify the account is active in `users`. |
| Maven cannot compile | Confirm JDK 21 is installed and Maven is using that JDK. |
| Maven cannot create its local repository | Check Maven's configured local repository path and write permissions. |

## Project Notes

This repository is a Capstone 2 project.

## Authors

- **Laroa, John Cristian** — Group Leader
- **Sy, franz clarence**
- **Lorica, Reina angeleigh**
- **Rañola, Cassandramher**
- **Alvarez, Moises ker**

## Acknowledgements
- **Jareth Ronquillo and Joysis Tech Voc Inc.**
