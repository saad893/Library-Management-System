# 📚 Library Management System

A full-stack **Library Management System** built with **Spring Boot** and **MySQL**, featuring a modern web-based UI for managing books, members, transactions, fines, and reports — all from a single dashboard.

---

## 👨‍💻 Authors

| Name | Role |
|------|------|
| **Muhammad Mamoon** | Developer |
| **Syed Muhammad Saad Hasham** | Developer |

---

## 🚀 Features

- 🔐 **Authentication** — Secure login system with role-based access (Admin / Librarian)
- 📖 **Book Management** — Add, edit, search, and track books with ISBN, category, rack number, and availability
- 👥 **Member Management** — Register and manage library members with full profile details
- 🔄 **Transaction Management** — Issue and return books, track due dates and status
- 💰 **Fine System** — Automatic fine calculation for overdue returns
- 📊 **Reports & Analytics** — Generate detailed reports and view dashboard statistics
- 🏷️ **Category & Publisher Management** — Organize books by categories and publishers
- 🗃️ **Audit Log** — Track all user actions for accountability
- 📑 **PDF Reports** — Export reports to PDF using iText 7

---

## 🛠️ Tech Stack

| Layer | Technology |
|-------|-----------|
| Backend | Java 17, Spring Boot 3.2.0 |
| Database | MySQL 8.x |
| Frontend | HTML5, CSS3, Vanilla JavaScript |
| ORM/DB Access | Spring JDBC (JdbcTemplate) |
| PDF Generation | iText 7 |
| Build Tool | Maven |

---

## 🗄️ Database Schema

### ERD — Table Structure

![Database Structure](structure.png)

### ERD — Relationships

![Entity Relationships](relationships.png)

The database consists of **15 tables** across 5 categories:

- **Core:** `users`, `members`, `staff`
- **Catalogue:** `books`, `authors`, `categories`, `publishers`
- **Circulation:** `transactions`, `fines`, `reservations`
- **Junction:** `book_authors`, `member_departments`
- **System:** `departments`, `audit_log`, `reports_meta`

---

## 📁 Project Structure

```
LibraryMS/
├── src/
│   └── main/
│       ├── java/com/library/
│       │   ├── LibraryApplication.java       # Entry point
│       │   ├── controller/                   # REST Controllers
│       │   │   ├── AuthController.java
│       │   │   ├── BookController.java
│       │   │   ├── MemberController.java
│       │   │   ├── TransactionController.java
│       │   │   ├── ReportController.java
│       │   │   └── DashboardController.java
│       │   ├── model/                        # Data Models (POJOs)
│       │   │   ├── Book.java
│       │   │   ├── Member.java
│       │   │   ├── Transaction.java
│       │   │   ├── Fine.java
│       │   │   ├── Author.java
│       │   │   ├── Category.java
│       │   │   ├── User.java
│       │   │   └── DashboardStats.java
│       │   ├── repository/                   # Database Access Layer
│       │   ├── service/                      # Business Logic Layer
│       │   └── exception/                    # Exception Handling
│       └── resources/
│           ├── application.properties
│           └── static/                       # Frontend Pages
│               ├── Login.html
│               ├── index.html                # Dashboard
│               ├── books.html
│               ├── members.html
│               ├── transaction.html
│               ├── reports.html
│               └── css/style.css
├── database/
│   └── Librarydb.sql                         # Full database schema + seed data
├── ERD diagram/
│   ├── LibraryMS_ERD.html
│   ├── structure.png
│   └── relationships.png
├── Documentation/
│   └── LibraryMS_Documentation.docx
└── pom.xml
```

---

## ⚙️ Prerequisites

- Java 17+
- Maven 3.8+
- MySQL 8.x
- Any modern web browser

---

## 🔧 Setup & Installation

### 1. Clone the Repository

```bash
git clone https://github.com/your-username/LibraryMS.git
cd LibraryMS
```

### 2. Set Up the Database

Open MySQL and run the provided SQL script:

```sql
SOURCE database/Librarydb.sql;
```

### 3. Configure Database Connection

Edit `src/main/resources/application.properties`:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/LibraryDB?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC
spring.datasource.username=root
spring.datasource.password=your_password
```

### 4. Build & Run

```bash
mvn clean install
mvn spring-boot:run
```

### 5. Access the Application

Open your browser and navigate to:

```
http://localhost:8080/Login.html
```

---

## 📡 API Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/auth/login` | User login |
| GET | `/api/books` | Get all books |
| POST | `/api/books` | Add a new book |
| PUT | `/api/books/{id}` | Update a book |
| DELETE | `/api/books/{id}` | Delete a book |
| GET | `/api/members` | Get all members |
| POST | `/api/members` | Add a new member |
| GET | `/api/transactions` | Get all transactions |
| POST | `/api/transactions/issue` | Issue a book |
| POST | `/api/transactions/return` | Return a book |
| GET | `/api/reports/...` | Generate reports |
| GET | `/api/dashboard/stats` | Dashboard statistics |

---



## 🤝 Contributing

1. Fork the repository
2. Create your feature branch (`git checkout -b feature/AmazingFeature`)
3. Commit your changes (`git commit -m 'Add some AmazingFeature'`)
4. Push to the branch (`git push origin feature/AmazingFeature`)
5. Open a Pull Request

---

> Built with ❤️ by Muhammad Mamoon & Syed Muhammad Saad Hasham
