
# 🍽️ SmartBite – Unified Restaurant Management System

SmartBite is a group-developed restaurant management platform built to integrate multiple restaurant operations into one centralized application.

The system was developed using Java, Spring Boot, Spring Security, Spring Data JPA, Thymeleaf, and Microsoft SQL Server.

## 📌 Project Overview

SmartBite brings together six major restaurant management functions:

1. **Customer Ordering & Menu Management** – Online food ordering, menu browsing, shopping cart, and payment management.
2. **Restaurant Operations** – Order tracking, staff management, scheduling, and sales reports.
3. **Kitchen Display System** – Kitchen order queue and food preparation status management.
4. **Inventory Management** – Stock monitoring, ingredient tracking, and low-stock alerts.
5. **Delivery & Dispatch Management** – Rider management, delivery assignments, and delivery status notifications.
6. **System Administration** – User management, role-based access control, and system settings.

## 🚚 Delivery & Dispatch Management

My main contribution to this group project focused on the Delivery & Dispatch Management module.

Key functionalities include:

- Managing delivery assignments.
- Assigning available riders to deliveries.
- Managing delivery information.
- Tracking delivery progress.
- Updating delivery statuses.
- Supporting communication between delivery coordinators and riders.

Delivery workflow includes:

`Pending → Picked Up → On the Way → Delivered`

## 🛠️ Technologies Used

| Category | Technologies |
|---|---|
| Programming Language | Java |
| Backend Framework | Spring Boot |
| Security | Spring Security |
| Data Access | Spring Data JPA |
| Frontend | Thymeleaf, HTML, CSS, JavaScript |
| Database | Microsoft SQL Server |
| Build Tool | Maven |
| Version Control | Git & GitHub |

## 🏗️ Project Structure

```text
smartbite/
│
├── src/
│   ├── main/
│   │   ├── java/
│   │   └── resources/
│   └── test/
│
├── database/
├── docs/
├── .gitignore
├── mvnw
├── mvnw.cmd
├── pom.xml
└── README.md
```

## ⚙️ Prerequisites

- Java JDK (version specified in pom.xml)
- Apache Maven
- Microsoft SQL Server
- IntelliJ IDEA (recommended)

## 🚀 Getting Started

### 1. Clone the Repository

```bash
git clone YOUR_GITHUB_REPOSITORY_URL
```

### 2. Open the Project

Open the project in IntelliJ IDEA and allow Maven to load the dependencies.

### 3. Configure the Database

Create the database in Microsoft SQL Server according to the project's database configuration.

```sql
CREATE DATABASE smartbite_unified;
```

Configure the following environment variables:

```text
DB_HOST=localhost
DB_PORT=1433
DB_NAME=smartbite_unified
DB_USERNAME=your_database_username
DB_PASSWORD=your_database_password
```

Never publish actual database credentials.

### 4. Build the Project

```bash
mvn clean install
```

### 5. Run the Application

```bash
mvn spring-boot:run
```

Access the application at:

http://localhost:8080

## 📚 Documentation

Additional project documentation is available in the `docs/` directory.

Documentation includes:

- System architecture
- Database design
- Security audit
- API documentation
- Integration details
- Module responsibilities
- Deployment documentation

## 🎓 Academic Project

**Project:** SmartBite – Unified Restaurant Management System

**Institution:** Sri Lanka Institute of Information Technology (SLIIT)

**Academic Level:** Year 2 – Semester 1

**Project Type:** Group Project

---

Developed as part of the university academic coursework.
