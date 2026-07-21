# 📚 BiblioTrack – Library Management System

A clean desktop application for small libraries to manage their book catalogue,
track borrowing and returns, and calculate overdue fines — all in one place.

---

## Screenshots

> _Add screenshots to the `Screenshots/` folder._

---

## Features

| Feature | Description |
|---|---|
| 🔐 Login | Secure staff login (admin / librarian roles) |
| 📖 Books | Add, edit, delete books from the catalogue |
| 🔍 Search | Search by title or author instantly |
| 🟢 Availability | See how many copies are available at a glance |
| ➕ Borrow | Record who borrowed which book and when it's due |
| ↩ Return | Mark books as returned with one click |
| 💰 Fine Calculation | Automatic $0.50 / day overdue fine |
| 📋 History | Full borrow / return history log |

---

## Technologies

| Layer | Technology |
|---|---|
| Language | Java 17 |
| UI | JavaFX 17 |
| Database | MySQL 8 |
| DB Driver | JDBC – MySQL Connector/J 8.0.33 |
| Build Tool | Maven |

---

## Project Structure

```
BiblioTrack/
├── pom.xml
├── database/
│   └── library_db.sql          ← run this first
├── src/main/
│   ├── java/com/library/
│   │   ├── Main.java
│   │   ├── db/DBConnection.java
│   │   ├── model/              ← Book, BorrowRecord, User
│   │   ├── dao/                ← BookDAO, BorrowDAO, UserDAO
│   │   └── controller/         ← one controller per screen
│   └── resources/fxml/         ← FXML layout files
└── README.md
```

---

## Setup & Run

### 1. Create the Database

Open MySQL Workbench or your terminal and run:

```sql
source database/library_db.sql
```

This creates the `library_db` database, all tables, and loads sample books.

### 2. Set Your MySQL Password

Edit `src/main/java/com/library/db/DBConnection.java`:

```java
private static final String USER     = "root";
private static final String PASSWORD = "your_mysql_password";
```

### 3. Build & Run

```bash
mvn clean javafx:run
```

> Requires Java 17+ and Maven installed.

---

## Default Login

| Field | Value |
|---|---|
| Username | `admin` |
| Password | `admin123` |

---

## Database Schema

```sql
users          (id, username, password, role)
books          (id, title, author, isbn, category, total_copies, available)
borrow_records (id, book_id, borrower_name, borrow_date, due_date, return_date, fine, status)
```

---

## Design Philosophy

- **One class, one job** — models, DAOs, and controllers are fully separated
- **SQL stays in DAOs** — controllers never touch the database directly
- **One screen = one FXML + one controller** — easy to find and modify anything
- **Auto fine calculation** — $0.50 per overdue day, computed automatically at return

---

## License

MIT © 2024 manzifred
