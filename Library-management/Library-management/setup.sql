-- Database Setup Script for Library Management System
-- Use this script to initialize the database and tables required for the project.

-- 1. Create Database
CREATE DATABASE IF NOT EXISTS library;
USE library;

-- 2. Create Login Table (for Authentication)
CREATE TABLE IF NOT EXISTS login (
    userid VARCHAR(100) NOT NULL PRIMARY KEY,
    password VARCHAR(100) NOT NULL
);

-- Insert default admin user
INSERT INTO login (userid, password) VALUES ('admin@gmail.com', 'admin123');
 
-- 3. Create Book Table
CREATE TABLE IF NOT EXISTS book (
    id VARCHAR(50) NOT NULL PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    publisher VARCHAR(255),
    price DECIMAL(10, 2),
    year INT,
    status VARCHAR(20) DEFAULT 'Available'
);

-- Insert some sample books
INSERT INTO book (id, name, publisher, price, year, status) VALUES 
('B001', 'The Great Gatsby', 'Scribner', 15.99, 1925, 'Available'),
('B002', 'Effective Java', 'Addison-Wesley', 45.50, 2018, 'Available'),
('B003', 'Clean Code', 'Prentice Hall', 40.00, 2008, 'Available');

-- 4. Create Student Table
CREATE TABLE IF NOT EXISTS student (
    student_id VARCHAR(50) NOT NULL PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    year INT,
    semester INT,
    course VARCHAR(100),
    branch VARCHAR(100)
);


INSERT INTO student (student_id, name, year, semester, course, branch) VALUES 
('S001', 'John Doe', 2, 1, 'B.Tech', 'CS'),
('S002', 'Jane Smith', 3, 2, 'B.Tech', 'IT');

-- 5. Create Issue Table (Active Issues)
CREATE TABLE IF NOT EXISTS issue (
    book_id VARCHAR(50) NOT NULL,
    book_name VARCHAR(255),
    student_id VARCHAR(50) NOT NULL,
    issue_date VARCHAR(20),  
    due_date VARCHAR(20),
    PRIMARY KEY (book_id, student_id),
    FOREIGN KEY (book_id) REFERENCES book(id),
    FOREIGN KEY (student_id) REFERENCES student(student_id)
);

-- 6. Create Issue History Table (Returned Books Log)
CREATE TABLE IF NOT EXISTS issue_history (
    id INT AUTO_INCREMENT PRIMARY KEY,
    book_id VARCHAR(50),
    book_name VARCHAR(255),
    student_id VARCHAR(50),
    student_name VARCHAR(255),
    issue_date VARCHAR(20),
    due_date VARCHAR(20),
    return_date VARCHAR(20),
    fine_amount DECIMAL(10,2) DEFAULT 0,
    status VARCHAR(20)
);
