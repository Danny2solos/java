/*
   Student Record Manager Database Script
   Run this script in SQL Server Management Studio (SSMS).
*/

IF DB_ID('StudentRecordManagerDB') IS NULL
BEGIN
    CREATE DATABASE StudentRecordManagerDB;
END
GO

USE StudentRecordManagerDB;
GO

IF OBJECT_ID('academic_records', 'U') IS NOT NULL
    DROP TABLE academic_records;
GO

IF OBJECT_ID('students', 'U') IS NOT NULL
    DROP TABLE students;
GO

CREATE TABLE students (
    id INT PRIMARY KEY IDENTITY(1,1),
    full_name NVARCHAR(255) NOT NULL,
    gender NVARCHAR(10),
    date_of_birth DATE,
    student_class NVARCHAR(50),
    contact_number NVARCHAR(50),
    address NVARCHAR(255)
);
GO

CREATE TABLE academic_records (
    id INT PRIMARY KEY IDENTITY(1,1),
    student_id INT NOT NULL,
    subject NVARCHAR(100),
    score INT,
    FOREIGN KEY (student_id) REFERENCES students(id)
);
GO

INSERT INTO students (full_name, gender, date_of_birth, student_class, contact_number, address)
VALUES
('Daniel Okoro', 'Male', '2008-04-15', 'SS2A', '08031234567', '12 Palm Grove, Ikeja'),
('Amina Yusuf', 'Female', '2007-11-02', 'SS3B', '08039876543', '24 Broad Street, Lagos Island'),
('Chinedu Eze', 'Male', '2009-01-29', 'JSS3C', '08145671234', '6 Unity Close, Surulere'),
('Fatima Bello', 'Female', '2008-08-09', 'SS1A', '07044556677', '17 Crescent Avenue, Yaba');
GO

INSERT INTO academic_records (student_id, subject, score)
VALUES
(1, 'Mathematics', 74),
(1, 'English', 68),
(1, 'Biology', 72),
(2, 'Mathematics', 84),
(2, 'Economics', 79),
(2, 'Government', 88),
(3, 'Mathematics', 45),
(3, 'English', 38),
(3, 'Basic Science', 49),
(4, 'Mathematics', 59),
(4, 'English', 63),
(4, 'Civic Education', 55);
GO

-- Useful check query
SELECT s.id,
       s.full_name,
       s.student_class,
       AVG(CAST(ar.score AS FLOAT)) AS average_score,
       CASE
           WHEN AVG(CAST(ar.score AS FLOAT)) >= 50 THEN 'Pass'
           ELSE 'Fail'
       END AS performance_status
FROM students s
LEFT JOIN academic_records ar ON s.id = ar.student_id
GROUP BY s.id, s.full_name, s.student_class
ORDER BY s.full_name;
GO
