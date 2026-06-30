-- ============================================================
--  LIBRARY MANAGEMENT SYSTEM — Complete Database Script
--  Roll No: DBS26CE4thAF001
--  Run this entire file in MySQL Workbench or CLI:
--      mysql -u root -p < LibraryDB_Complete.sql
-- ============================================================

DROP DATABASE IF EXISTS LibraryDB;
CREATE DATABASE LibraryDB CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE LibraryDB;

-- ============================================================
--  SECTION 1 : TABLES  (15 tables)
-- ============================================================

-- 1. users
CREATE TABLE users (
    user_id    INT AUTO_INCREMENT PRIMARY KEY,
    username   VARCHAR(50)  NOT NULL UNIQUE,
    password   VARCHAR(255) NOT NULL,
    role       ENUM('admin','librarian','member') NOT NULL DEFAULT 'member',
    is_active  TINYINT(1)   NOT NULL DEFAULT 1,
    created_at DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT chk_username_len CHECK (CHAR_LENGTH(username) >= 3)
);

-- 2. members
CREATE TABLE members (
    member_id   INT AUTO_INCREMENT PRIMARY KEY,
    user_id     INT          UNIQUE,
    full_name   VARCHAR(100) NOT NULL,
    email       VARCHAR(150) NOT NULL UNIQUE,
    phone       VARCHAR(20),
    dob         DATE,
    gender      ENUM('Male','Female','Other') NOT NULL DEFAULT 'Other',
    address     TEXT,
    photo_path  VARCHAR(255),
    is_active   TINYINT(1)  NOT NULL DEFAULT 1,
    joined_date DATE        NOT NULL DEFAULT (CURRENT_DATE),
    CONSTRAINT chk_email_format CHECK (email LIKE '%@%.%'),
    FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE SET NULL
);

-- 3. categories
CREATE TABLE categories (
    category_id   INT AUTO_INCREMENT PRIMARY KEY,
    category_name VARCHAR(100) NOT NULL UNIQUE,
    description   TEXT
);

-- 4. publishers
CREATE TABLE publishers (
    publisher_id   INT AUTO_INCREMENT PRIMARY KEY,
    publisher_name VARCHAR(150) NOT NULL UNIQUE,
    country        VARCHAR(80),
    website        VARCHAR(200)
);

-- 5. authors
CREATE TABLE authors (
    author_id  INT AUTO_INCREMENT PRIMARY KEY,
    first_name VARCHAR(80) NOT NULL,
    last_name  VARCHAR(80) NOT NULL,
    bio        TEXT,
    nationality VARCHAR(80)
);

-- 6. books
CREATE TABLE books (
    book_id      INT AUTO_INCREMENT PRIMARY KEY,
    title        VARCHAR(255) NOT NULL,
    isbn         VARCHAR(20)  NOT NULL UNIQUE,
    category_id  INT,
    publisher_id INT,
    edition      VARCHAR(20),
    pub_year     YEAR,
    total_copies INT          NOT NULL DEFAULT 1,
    available    INT          NOT NULL DEFAULT 1,
    rack_no      VARCHAR(10),
    description  TEXT,
    cover_path   VARCHAR(255),
    CONSTRAINT chk_copies       CHECK (total_copies >= 1),
    CONSTRAINT chk_available    CHECK (available >= 0),
    CONSTRAINT chk_avail_lte    CHECK (available <= total_copies),
    FOREIGN KEY (category_id)  REFERENCES categories(category_id)  ON DELETE SET NULL,
    FOREIGN KEY (publisher_id) REFERENCES publishers(publisher_id) ON DELETE SET NULL
);

-- 7. book_authors  (many-to-many)
CREATE TABLE book_authors (
    book_id   INT NOT NULL,
    author_id INT NOT NULL,
    PRIMARY KEY (book_id, author_id),
    FOREIGN KEY (book_id)   REFERENCES books(book_id)   ON DELETE CASCADE,
    FOREIGN KEY (author_id) REFERENCES authors(author_id) ON DELETE CASCADE
);

-- 8. transactions
CREATE TABLE transactions (
    tx_id       INT AUTO_INCREMENT PRIMARY KEY,
    member_id   INT         NOT NULL,
    book_id     INT         NOT NULL,
    issued_by   INT,                        -- user_id of librarian
    issue_date  DATE        NOT NULL DEFAULT (CURRENT_DATE),
    due_date    DATE        NOT NULL,
    return_date DATE,
    status      ENUM('Issued','Returned','Overdue','Lost') NOT NULL DEFAULT 'Issued',
    remarks     VARCHAR(255),
    CONSTRAINT chk_due_after_issue CHECK (due_date > issue_date),
    FOREIGN KEY (member_id)  REFERENCES members(member_id) ON DELETE RESTRICT,
    FOREIGN KEY (book_id)    REFERENCES books(book_id)     ON DELETE RESTRICT,
    FOREIGN KEY (issued_by)  REFERENCES users(user_id)     ON DELETE SET NULL
);

-- 9. fines
CREATE TABLE fines (
    fine_id    INT AUTO_INCREMENT PRIMARY KEY,
    tx_id      INT            NOT NULL UNIQUE,
    amount     DECIMAL(8,2)   NOT NULL DEFAULT 0.00,
    paid       TINYINT(1)     NOT NULL DEFAULT 0,
    paid_date  DATE,
    CONSTRAINT chk_fine_positive CHECK (amount >= 0),
    FOREIGN KEY (tx_id) REFERENCES transactions(tx_id) ON DELETE CASCADE
);

-- 10. reservations
CREATE TABLE reservations (
    res_id     INT AUTO_INCREMENT PRIMARY KEY,
    member_id  INT  NOT NULL,
    book_id    INT  NOT NULL,
    res_date   DATE NOT NULL DEFAULT (CURRENT_DATE),
    expiry     DATE NOT NULL,
    status     ENUM('Pending','Fulfilled','Cancelled','Expired') NOT NULL DEFAULT 'Pending',
    CONSTRAINT chk_expiry_after_res CHECK (expiry > res_date),
    FOREIGN KEY (member_id) REFERENCES members(member_id) ON DELETE CASCADE,
    FOREIGN KEY (book_id)   REFERENCES books(book_id)     ON DELETE CASCADE
);

-- 11. staff
CREATE TABLE staff (
    staff_id   INT AUTO_INCREMENT PRIMARY KEY,
    user_id    INT          NOT NULL UNIQUE,
    full_name  VARCHAR(100) NOT NULL,
    email      VARCHAR(150) NOT NULL UNIQUE,
    phone      VARCHAR(20),
    position   VARCHAR(80)  NOT NULL DEFAULT 'Librarian',
    salary     DECIMAL(10,2),
    hire_date  DATE         NOT NULL DEFAULT (CURRENT_DATE),
    CONSTRAINT chk_salary_positive CHECK (salary IS NULL OR salary >= 0),
    FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE
);

-- 12. departments
CREATE TABLE departments (
    dept_id   INT AUTO_INCREMENT PRIMARY KEY,
    dept_name VARCHAR(100) NOT NULL UNIQUE,
    location  VARCHAR(150)
);

-- 13. member_departments  (a member belongs to a dept, e.g. university dept)
CREATE TABLE member_departments (
    member_id INT NOT NULL,
    dept_id   INT NOT NULL,
    PRIMARY KEY (member_id, dept_id),
    FOREIGN KEY (member_id) REFERENCES members(member_id) ON DELETE CASCADE,
    FOREIGN KEY (dept_id)   REFERENCES departments(dept_id) ON DELETE CASCADE
);

-- 14. audit_log
CREATE TABLE audit_log (
    log_id     INT AUTO_INCREMENT PRIMARY KEY,
    user_id    INT,
    action     VARCHAR(100) NOT NULL,
    table_name VARCHAR(50),
    record_id  INT,
    log_time   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    details    TEXT,
    FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE SET NULL
);

-- 15. reports_meta
CREATE TABLE reports_meta (
    report_id   INT AUTO_INCREMENT PRIMARY KEY,
    report_name VARCHAR(150) NOT NULL,
    generated_by INT,
    generated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    params       TEXT,
    FOREIGN KEY (generated_by) REFERENCES users(user_id) ON DELETE SET NULL
);


-- ============================================================
--  SECTION 2 : CONSTRAINTS (summary — already embedded above)
--  Extra named constraints listed for clarity:
--    1.  books.isbn           UNIQUE
--    2.  members.email        UNIQUE + CHECK (email LIKE '%@%.%')
--    3.  users.username       UNIQUE + CHECK (CHAR_LENGTH >= 3)
--    4.  books.total_copies   CHECK >= 1
--    5.  books.available      CHECK >= 0
--    6.  books.available      CHECK <= total_copies
--    7.  transactions.due_date CHECK > issue_date
--    8.  fines.amount         CHECK >= 0
--    9.  reservations.expiry  CHECK > res_date
--   10.  staff.salary         CHECK >= 0
-- ============================================================


-- ============================================================
--  SECTION 3 : DEFAULT / SEED DATA
-- ============================================================

-- Users (passwords stored plain-text for uni project)
INSERT INTO users (username, password, role) VALUES
('admin',     'admin123',     'admin'),
('librarian1','lib123',       'librarian'),
('alice',     'alice123',     'member'),
('bob',       'bob123',       'member'),
('charlie',   'charlie123',   'member');

-- Categories
INSERT INTO categories (category_name, description) VALUES
('Computer Science', 'Books related to programming, algorithms, databases'),
('Mathematics',      'Pure and applied mathematics'),
('Physics',          'Classical and modern physics'),
('Literature',       'Novels, poetry and short stories'),
('History',          'World and regional history'),
('Engineering',      'Civil, mechanical, electrical engineering');

-- Publishers
INSERT INTO publishers (publisher_name, country, website) VALUES
('Pearson Education', 'USA',  'https://www.pearson.com'),
('McGraw-Hill',       'USA',  'https://www.mheducation.com'),
('Oxford Press',      'UK',   'https://www.oup.com'),
('Springer',          'DE',   'https://www.springer.com'),
('Packt Publishing',  'UK',   'https://www.packtpub.com');

-- Authors
INSERT INTO authors (first_name, last_name, nationality) VALUES
('Thomas', 'Cormen',      'American'),
('Robert', 'Sedgewick',   'American'),
('James',  'Gosling',     'Canadian'),
('Donald', 'Knuth',       'American'),
('Andrew', 'Tanenbaum',   'Dutch'),
('Ramez',  'Elmasri',     'American'),
('Jane',   'Austen',      'British'),
('George', 'Orwell',      'British');

-- Books
INSERT INTO books (title, isbn, category_id, publisher_id, edition, pub_year, total_copies, available, rack_no) VALUES
('Introduction to Algorithms',          '978-0262033848', 1, 1, '4th', 2022, 5, 5, 'A1'),
('Algorithms, 4th Edition',             '978-0321573513', 1, 1, '4th', 2011, 3, 3, 'A2'),
('Database System Concepts',            '978-0078022159', 1, 2, '7th', 2019, 4, 4, 'A3'),
('Computer Networks',                   '978-0132126953', 1, 1, '5th', 2010, 3, 3, 'B1'),
('Clean Code',                          '978-0132350884', 1, 2, '1st', 2008, 5, 5, 'B2'),
('Fundamentals of Database Systems',    '978-0133970777', 1, 1, '7th', 2015, 4, 4, 'A4'),
('Calculus Early Transcendentals',      '978-1285741550', 2, 2, '8th', 2015, 3, 3, 'C1'),
('Linear Algebra and Its Applications', '978-0321982384', 2, 1, '5th', 2016, 2, 2, 'C2'),
('University Physics',                  '978-0133969290', 3, 1, '14th',2015, 4, 4, 'D1'),
('Pride and Prejudice',                 '978-0141439518', 4, 3, '1st', 1813, 6, 6, 'E1'),
('Nineteen Eighty-Four',                '978-0451524935', 4, 3, '1st', 1949, 5, 5, 'E2'),
('A Brief History of Time',             '978-0553380163', 3, 2, '1st', 1988, 3, 3, 'D2'),
('The Art of Computer Programming',     '978-0201896831', 1, 1, '3rd', 1997, 2, 2, 'A5'),
('Modern Operating Systems',            '978-0136006633', 1, 1, '4th', 2014, 3, 3, 'B3'),
('Sapiens: A Brief History',            '978-0062316097', 5, 3, '1st', 2011, 4, 4, 'F1');

-- book_authors
INSERT INTO book_authors VALUES
(1,1),(1,2),(2,2),(3,6),(4,5),(5,3),(6,6),(13,4),(14,5);

-- Members
INSERT INTO members (user_id, full_name, email, phone, dob, gender, address, joined_date) VALUES
(3,'Alice Khan',   'alice@uni.edu',   '0300-1111111','2000-05-10','Female','Block A, Lahore', '2024-01-15'),
(4,'Bob Ahmed',    'bob@uni.edu',     '0300-2222222','1999-08-22','Male',  'Block B, Lahore', '2024-02-01'),
(5,'Charlie Raza', 'charlie@uni.edu', '0300-3333333','2001-03-30','Male',  'Block C, Lahore', '2024-03-10');

-- Staff
INSERT INTO staff (user_id, full_name, email, phone, position, salary, hire_date) VALUES
(2,'Sara Malik','sara@library.edu','0300-9999999','Librarian',45000.00,'2023-06-01');

-- Departments
INSERT INTO departments (dept_name, location) VALUES
('Computer Science',  'Block CS'),
('Mathematics',       'Block M'),
('Physics',           'Block P'),
('Electrical Engg',   'Block EE'),
('Administration',    'Main Block');

-- member_departments
INSERT INTO member_departments VALUES (1,1),(2,1),(3,2);

-- Default transactions (3 — required by assignment)
INSERT INTO transactions (member_id, book_id, issued_by, issue_date, due_date, status) VALUES
(1, 1, 2, '2025-01-10', '2025-01-24', 'Returned'),
(2, 3, 2, '2025-02-05', '2025-02-19', 'Overdue'),
(3, 5, 2, '2025-03-01', '2025-03-15', 'Issued');

-- Update available count for issued books
UPDATE books SET available = available - 1 WHERE book_id IN (3,5);

-- Fines for overdue transaction
INSERT INTO fines (tx_id, amount, paid) VALUES (2, 70.00, 0);

-- Reservations
INSERT INTO reservations (member_id, book_id, res_date, expiry, status) VALUES
(1, 13, '2025-04-01', '2025-04-08', 'Pending'),
(2, 14, '2025-04-02', '2025-04-09', 'Pending');


-- ============================================================
--  SECTION 4 : VIEWS  (5 views)
-- ============================================================

-- View 1: Currently issued books with member info
CREATE OR REPLACE VIEW vw_issued_books AS
SELECT
    t.tx_id,
    m.full_name   AS member_name,
    m.email       AS member_email,
    b.title       AS book_title,
    b.isbn,
    t.issue_date,
    t.due_date,
    t.status,
    DATEDIFF(CURRENT_DATE, t.due_date) AS days_overdue
FROM transactions t
JOIN members m ON t.member_id = m.member_id
JOIN books   b ON t.book_id   = b.book_id
WHERE t.status IN ('Issued','Overdue');

-- View 2: Book availability summary
CREATE OR REPLACE VIEW vw_book_availability AS
SELECT
    b.book_id,
    b.title,
    b.isbn,
    c.category_name,
    b.total_copies,
    b.available,
    (b.total_copies - b.available) AS issued_count,
    b.rack_no
FROM books b
LEFT JOIN categories c ON b.category_id = c.category_id;

-- View 3: Member borrowing history
CREATE OR REPLACE VIEW vw_member_history AS
SELECT
    m.member_id,
    m.full_name,
    b.title          AS book_title,
    t.issue_date,
    t.due_date,
    t.return_date,
    t.status,
    COALESCE(f.amount,0) AS fine_amount,
    f.paid               AS fine_paid
FROM members m
JOIN transactions t ON m.member_id = t.member_id
JOIN books        b ON t.book_id   = b.book_id
LEFT JOIN fines   f ON t.tx_id     = f.tx_id;

-- View 4: Overdue report
CREATE OR REPLACE VIEW vw_overdue_report AS
SELECT
    t.tx_id,
    m.full_name                                AS member_name,
    m.email,
    b.title                                    AS book_title,
    t.due_date,
    DATEDIFF(CURRENT_DATE, t.due_date)         AS days_late,
    DATEDIFF(CURRENT_DATE, t.due_date) * 10.00 AS estimated_fine
FROM transactions t
JOIN members m ON t.member_id = m.member_id
JOIN books   b ON t.book_id   = b.book_id
WHERE t.status IN ('Issued','Overdue')
  AND t.due_date < CURRENT_DATE;

-- View 5: Books per category report
CREATE OR REPLACE VIEW vw_category_report AS
SELECT
    c.category_name,
    COUNT(b.book_id)     AS total_books,
    SUM(b.total_copies)  AS total_copies,
    SUM(b.available)     AS available_copies
FROM categories c
LEFT JOIN books b ON c.category_id = b.category_id
GROUP BY c.category_id, c.category_name;


-- ============================================================
--  SECTION 5 : STORED PROCEDURES  (3 procedures)
-- ============================================================

DELIMITER $$

-- Procedure 1: Issue a book (with transaction safety)
CREATE PROCEDURE sp_issue_book(
    IN  p_member_id  INT,
    IN  p_book_id    INT,
    IN  p_issued_by  INT,
    IN  p_days       INT,        -- loan period in days
    OUT p_tx_id      INT,
    OUT p_message    VARCHAR(255)
)
BEGIN
    DECLARE v_available INT DEFAULT 0;
    DECLARE v_active    INT DEFAULT 0;
    DECLARE EXIT HANDLER FOR SQLEXCEPTION
    BEGIN
        ROLLBACK;
        SET p_message = 'Error: transaction rolled back.';
        SET p_tx_id   = -1;
    END;

    START TRANSACTION;

    SELECT available INTO v_available FROM books   WHERE book_id   = p_book_id   FOR UPDATE;
    SELECT is_active  INTO v_active   FROM members WHERE member_id = p_member_id FOR UPDATE;

    IF v_active = 0 THEN
        SET p_message = 'Error: Member is not active.';
        SET p_tx_id   = -1;
        ROLLBACK;
    ELSEIF v_available <= 0 THEN
        SET p_message = 'Error: No copies available.';
        SET p_tx_id   = -1;
        ROLLBACK;
    ELSE
        INSERT INTO transactions(member_id, book_id, issued_by, issue_date, due_date, status)
        VALUES (p_member_id, p_book_id, p_issued_by,
                CURRENT_DATE, DATE_ADD(CURRENT_DATE, INTERVAL p_days DAY), 'Issued');

        SET p_tx_id = LAST_INSERT_ID();
        UPDATE books SET available = available - 1 WHERE book_id = p_book_id;

        INSERT INTO audit_log(user_id, action, table_name, record_id, details)
        VALUES(p_issued_by,'ISSUE_BOOK','transactions', p_tx_id,
               CONCAT('Book ',p_book_id,' issued to member ',p_member_id));

        SET p_message = CONCAT('Success: Book issued. TX ID = ', p_tx_id);
        COMMIT;
    END IF;
END$$

-- Procedure 2: Return a book and calculate fine
CREATE PROCEDURE sp_return_book(
    IN  p_tx_id    INT,
    IN  p_user_id  INT,
    OUT p_fine     DECIMAL(8,2),
    OUT p_message  VARCHAR(255)
)
BEGIN
    DECLARE v_due     DATE;
    DECLARE v_book_id INT;
    DECLARE v_status  VARCHAR(20);
    DECLARE EXIT HANDLER FOR SQLEXCEPTION
    BEGIN
        ROLLBACK;
        SET p_message = 'Error: return rolled back.';
    END;

    START TRANSACTION;

    SELECT due_date, book_id, status
      INTO v_due, v_book_id, v_status
      FROM transactions WHERE tx_id = p_tx_id FOR UPDATE;

    IF v_status NOT IN ('Issued','Overdue') THEN
        SET p_message = 'Error: Book already returned or invalid TX.';
        SET p_fine    = 0;
        ROLLBACK;
    ELSE
        SET p_fine = GREATEST(0, DATEDIFF(CURRENT_DATE, v_due)) * 10.00;

        UPDATE transactions
           SET status      = 'Returned',
               return_date = CURRENT_DATE
         WHERE tx_id = p_tx_id;

        UPDATE books SET available = available + 1 WHERE book_id = v_book_id;

        IF p_fine > 0 THEN
            INSERT INTO fines(tx_id, amount, paid)
            VALUES(p_tx_id, p_fine, 0)
            ON DUPLICATE KEY UPDATE amount = p_fine;
        END IF;

        INSERT INTO audit_log(user_id, action, table_name, record_id, details)
        VALUES(p_user_id,'RETURN_BOOK','transactions', p_tx_id,
               CONCAT('Book returned. Fine = ', p_fine));

        SET p_message = CONCAT('Success: Book returned. Fine = PKR ', p_fine);
        COMMIT;
    END IF;
END$$

-- Procedure 3: Generate overdue list report (parameterized)
CREATE PROCEDURE sp_overdue_report(
    IN p_dept_id   INT,     -- NULL = all departments
    IN p_min_days  INT      -- minimum days overdue
)
BEGIN
    SELECT
        t.tx_id,
        m.full_name,
        m.email,
        b.title,
        t.due_date,
        DATEDIFF(CURRENT_DATE, t.due_date)          AS days_late,
        DATEDIFF(CURRENT_DATE, t.due_date) * 10.00  AS fine_estimate,
        COALESCE(d.dept_name, 'N/A')                AS department
    FROM transactions t
    JOIN members        m  ON t.member_id  = m.member_id
    JOIN books          b  ON t.book_id    = b.book_id
    LEFT JOIN member_departments md ON md.member_id = m.member_id
    LEFT JOIN departments        d  ON d.dept_id    = md.dept_id
    WHERE t.status IN ('Issued','Overdue')
      AND t.due_date < CURRENT_DATE
      AND DATEDIFF(CURRENT_DATE, t.due_date) >= p_min_days
      AND (p_dept_id IS NULL OR md.dept_id = p_dept_id)
    ORDER BY days_late DESC;
END$$

DELIMITER ;


-- ============================================================
--  SECTION 6 : TRIGGERS  (2 triggers)
-- ============================================================

DELIMITER $$

-- Trigger 1: AFTER INSERT on transactions — log it
CREATE TRIGGER trg_after_issue
AFTER INSERT ON transactions
FOR EACH ROW
BEGIN
    INSERT INTO audit_log(user_id, action, table_name, record_id, details, log_time)
    VALUES (NEW.issued_by, 'BOOK_ISSUED', 'transactions', NEW.tx_id,
            CONCAT('member_id=',NEW.member_id,', book_id=',NEW.book_id,
                   ', due=',NEW.due_date),
            NOW());
END$$

-- Trigger 2: BEFORE UPDATE on transactions — auto-set status to Overdue
CREATE TRIGGER trg_before_update_tx
BEFORE UPDATE ON transactions
FOR EACH ROW
BEGIN
    IF NEW.status = 'Issued' AND NEW.due_date < CURRENT_DATE THEN
        SET NEW.status = 'Overdue';
    END IF;
END$$

DELIMITER ;


-- ============================================================
--  SECTION 7 : SAMPLE QUERY — how to call stored procedures
-- ============================================================
/*
-- Issue book example:
SET @txid = 0; SET @msg = '';
CALL sp_issue_book(1, 2, 2, 14, @txid, @msg);
SELECT @txid, @msg;

-- Return book example:
SET @fine = 0; SET @msg = '';
CALL sp_return_book(1, 2, @fine, @msg);
SELECT @fine, @msg;

-- Overdue report (all depts, >= 0 days late):
CALL sp_overdue_report(NULL, 0);

-- Use views:
SELECT * FROM vw_issued_books;
SELECT * FROM vw_book_availability;
SELECT * FROM vw_overdue_report;
SELECT * FROM vw_member_history;
SELECT * FROM vw_category_report;
*/

-- ============================================================
--  END OF SCRIPT
-- ============================================================