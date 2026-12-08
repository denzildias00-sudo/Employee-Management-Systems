CREATE DATABASE IF NOT EXISTS employee_db;
USE employee_db;

CREATE TABLE IF NOT EXISTS Employee (
    Empno INT PRIMARY KEY AUTO_INCREMENT,
    EmpName VARCHAR(100) NOT NULL,
    DoJ DATE NOT NULL,
    Gender VARCHAR(10) NOT NULL,
    Bsalary DECIMAL(10,2) NOT NULL
);

-- Optional sample records for initial testing:
INSERT INTO Employee (EmpName, DoJ, Gender, Bsalary) VALUES
('Rahul Sharma', '2020-05-15', 'Male', 35000.00),
('Ananya Rao', '2019-08-10', 'Female', 42000.00),
('Arjun Kumar', '2022-01-20', 'Male', 28000.00);
