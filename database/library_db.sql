-- ============================================
--   Library Management System - Database Setup
-- ============================================

CREATE DATABASE IF NOT EXISTS library_db;
USE library_db;

-- ─────────────────────────────────────────────
-- Table: users  (staff who log in)
-- ─────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS users (
    id       INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50)  NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    role     ENUM('admin','librarian') DEFAULT 'librarian',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- ─────────────────────────────────────────────
-- Table: books
-- ─────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS books (
    id            INT AUTO_INCREMENT PRIMARY KEY,
    title         VARCHAR(200) NOT NULL,
    author        VARCHAR(100) NOT NULL,
    isbn          VARCHAR(20)  UNIQUE,
    category      VARCHAR(50),
    total_copies  INT  NOT NULL DEFAULT 1,
    available     INT  NOT NULL DEFAULT 1,
    added_on      DATE DEFAULT (CURRENT_DATE)
);

-- ─────────────────────────────────────────────
-- Table: borrow_records
-- ─────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS borrow_records (
    id            INT AUTO_INCREMENT PRIMARY KEY,
    book_id       INT  NOT NULL,
    borrower_name VARCHAR(100) NOT NULL,
    borrow_date   DATE NOT NULL DEFAULT (CURRENT_DATE),
    due_date      DATE NOT NULL,
    return_date   DATE,
    fine          DECIMAL(6,2) DEFAULT 0.00,
    status        ENUM('borrowed','returned') DEFAULT 'borrowed',
    FOREIGN KEY (book_id) REFERENCES books(id) ON DELETE CASCADE
);

-- ─────────────────────────────────────────────
-- Default admin account  (password: admin123)
-- ─────────────────────────────────────────────
INSERT IGNORE INTO users (username, password, role)
VALUES ('admin', 'admin123', 'admin');

-- Sample books
INSERT IGNORE INTO books (title, author, isbn, category, total_copies, available) VALUES
('Clean Code',                'Robert C. Martin', '9780132350884', 'Programming', 3, 3),
('The Pragmatic Programmer',  'David Thomas',     '9780135957059', 'Programming', 2, 2),
('Introduction to Algorithms','Thomas H. Cormen', '9780262033848', 'Computer Science', 2, 2),
('Design Patterns',           'Gang of Four',     '9780201633610', 'Programming', 1, 1),
('Harry Potter & Sorcerer',   'J.K. Rowling',     '9780439708180', 'Fiction',     4, 4);
