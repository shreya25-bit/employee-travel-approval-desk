DROP DATABASE IF EXISTS travel_approval_desk;
CREATE DATABASE travel_approval_desk;
USE travel_approval_desk;

-- Department Table
CREATE TABLE Department (
    dept_id INT AUTO_INCREMENT PRIMARY KEY,
    dept_name VARCHAR(60) NOT NULL UNIQUE,
    expense_limit DECIMAL(10,2) NOT NULL
);

-- Eligibility Category Table
CREATE TABLE Eligibility_Category (
    category_id INT AUTO_INCREMENT PRIMARY KEY,
    category_name VARCHAR(50) NOT NULL UNIQUE,
    max_expense_limit DECIMAL(10,2) NOT NULL
);

-- Employee Table
CREATE TABLE Employee (
    emp_id INT AUTO_INCREMENT PRIMARY KEY,
    emp_name VARCHAR(60) NOT NULL,
    email VARCHAR(80) NOT NULL UNIQUE,
    phone VARCHAR(15),
    dept_id INT NOT NULL,
    category_id INT NOT NULL,
    joined_date DATE,
    is_active TINYINT(1) NOT NULL DEFAULT 1,
    FOREIGN KEY (dept_id) REFERENCES Department(dept_id),
    FOREIGN KEY (category_id) REFERENCES Eligibility_Category(category_id)
);

-- Travel Request Table
CREATE TABLE Travel_Request (
    request_id INT AUTO_INCREMENT PRIMARY KEY,
    emp_id INT NOT NULL,
    destination VARCHAR(80) NOT NULL,
    purpose VARCHAR(150) NOT NULL,
    travel_date DATE NOT NULL,
    return_date DATE NOT NULL,
    estimated_expense DECIMAL(10,2) NOT NULL,
    status ENUM('Pending','Approved','Rejected') DEFAULT 'Pending',
    created_date DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (emp_id) REFERENCES Employee(emp_id),
    CHECK (return_date >= travel_date)
);

-- Approval History Table
CREATE TABLE Approval_History (
    history_id INT AUTO_INCREMENT PRIMARY KEY,
    request_id INT NOT NULL,
    approver_name VARCHAR(60) NOT NULL,
    decision ENUM('Approved','Rejected') NOT NULL,
    remarks VARCHAR(200) NOT NULL,
    decision_date DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (request_id) REFERENCES Travel_Request(request_id)
);

-- Department Data
INSERT INTO Department (dept_name, expense_limit)
VALUES
('Human Resources', 150000.00),
('Engineering', 250000.00);

-- Eligibility Category Data
INSERT INTO Eligibility_Category (category_name, max_expense_limit)
VALUES
('Junior Staff', 20000.00),
('Senior Staff', 40000.00);

-- Employee Data
INSERT INTO Employee
(emp_name, email, phone, dept_id, category_id, joined_date, is_active)
VALUES
('Aarav Sharma', 'aarav@company.com', '9876543210', 1, 1, '2025-06-01', 1),
('Diya Patel', 'diya@company.com', '9876543211', 2, 2, '2024-04-15', 1);

-- Travel Request Data
INSERT INTO Travel_Request
(emp_id, destination, purpose, travel_date, return_date, estimated_expense, status)
VALUES
(1, 'Delhi', 'Client Meeting', '2026-12-01', '2026-12-05', 15000.00, 'Approved'),
(2, 'Mumbai', 'Project Training', '2026-12-10', '2026-12-15', 25000.00, 'Pending');

-- Approval History Data
INSERT INTO Approval_History
(request_id, approver_name, decision, remarks)
VALUES
(1, 'HR Manager', 'Approved', 'Travel request approved');