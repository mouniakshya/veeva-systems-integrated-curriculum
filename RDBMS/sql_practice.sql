-- My SQL Practice: RDBMS (standard SQL)

-- ===== DDL and Constraints =====

-- Create a schema
CREATE SCHEMA college_practice;
SET SCHEMA 'college_practice';

-- Create related tables
CREATE TABLE department (
  dept_id   INT PRIMARY KEY,
  dept_name VARCHAR(50) NOT NULL UNIQUE
);
CREATE TABLE student (
  id      INT PRIMARY KEY,
  name    VARCHAR(50) NOT NULL,
  email   VARCHAR(100) UNIQUE,
  age     INT CHECK (age >= 18),
  marks   INT DEFAULT 0,
  dept_id INT,
  FOREIGN KEY (dept_id) REFERENCES department(dept_id)
);

-- Alter the table
ALTER TABLE student ADD COLUMN city VARCHAR(30);
ALTER TABLE student ALTER COLUMN city SET DATA TYPE VARCHAR(50);
ALTER TABLE student DROP COLUMN city;

-- ===== DML and Constraint Testing =====

-- Insert records
INSERT INTO department VALUES
 (1,'CSE'), (2,'ECE'), (3,'IT'), (4,'MECH');
INSERT INTO student VALUES
 (101,'Akash','akash@example.com',20,90,1),
 (102,'Ravi','ravi@example.com',21,75,2),
 (103,'Priya','priya@example.com',20,95,1),
 (104,'Kiran','kiran@example.com',22,65,3),
 (105,'Anu','anu@example.com',21,85,NULL);
SELECT * FROM student;
--  id  | name  |       email       | age | marks | dept_id
-- -----+-------+-------------------+-----+-------+---------
--  101 | Akash | akash@example.com |  20 |    90 |       1
--  102 | Ravi  | ravi@example.com  |  21 |    75 |       2
--  103 | Priya | priya@example.com |  20 |    95 |       1
--  104 | Kiran | kiran@example.com |  22 |    65 |       3
--  105 | Anu   | anu@example.com   |  21 |    85 |
-- (5 rows)

-- Primary key violation
-- INSERT INTO student (id,name) VALUES (101,'Ramu');
-- Error: duplicate key value violates unique constraint "student_pkey"

-- NOT NULL violation
-- INSERT INTO student (id,name) VALUES (106,NULL);
-- Error: null value in column "name" of relation "student" violates not-null constraint

-- UNIQUE violation
-- INSERT INTO student (id,name,email)
-- VALUES (106,'Ramu','ravi@example.com');
-- Error: duplicate key value violates unique constraint "student_email_key"

-- CHECK violation
-- INSERT INTO student (id,name,age) VALUES (106,'Ramu',15);
-- Error: new row for relation "student" violates check constraint "student_age_check"

-- FOREIGN KEY violation
-- INSERT INTO student (id,name,dept_id) VALUES (106,'Ramu',9);
-- Error: insert or update on table "student" violates foreign key constraint "student_dept_id_fkey"

-- DEFAULT value, then delete
INSERT INTO student (id,name) VALUES (106,'Ramu');
SELECT id, name, marks FROM student WHERE id = 106;
DELETE FROM student WHERE id = 106;
--  id  | name | marks
-- -----+------+-------
--  106 | Ramu |     0
-- (1 row)

-- TRUNCATE and DROP
CREATE TABLE temp_data (x INT);
INSERT INTO temp_data VALUES (1), (2);
TRUNCATE TABLE temp_data;
SELECT COUNT(*) FROM temp_data;
DROP TABLE temp_data;
--  count
-- -------
--      0
-- (1 row)

-- ===== Querying One Table =====

-- Choose columns and filter
SELECT name, marks FROM student WHERE marks > 80;
--  name  | marks
-- -------+-------
--  Akash |    90
--  Priya |    95
--  Anu   |    85
-- (3 rows)

-- AND, BETWEEN, IN
SELECT name, marks, dept_id FROM student
WHERE marks BETWEEN 70 AND 95 AND dept_id IN (1,2);
--  name  | marks | dept_id
-- -------+-------+---------
--  Akash |    90 |       1
--  Ravi  |    75 |       2
--  Priya |    95 |       1
-- (3 rows)

-- LIKE and IS NULL
SELECT name FROM student WHERE name LIKE 'A%';
SELECT name FROM student WHERE dept_id IS NULL;
--  name
-- -------
--  Akash
--  Anu
-- (2 rows)
--  name
-- ------
--  Anu
-- (1 row)

-- Sort and limit
SELECT name, marks FROM student
ORDER BY marks DESC
FETCH FIRST 3 ROWS ONLY;
--  name  | marks
-- -------+-------
--  Priya |    95
--  Akash |    90
--  Anu   |    85
-- (3 rows)

-- Aggregate functions
SELECT COUNT(*) AS total, MAX(marks) AS highest,
       MIN(marks) AS lowest, AVG(marks) AS average
FROM student;
--  total | highest | lowest |       average
-- -------+---------+--------+---------------------
--      5 |      95 |     65 | 82.0000000000000000
-- (1 row)

-- GROUP BY and HAVING
SELECT dept_id, COUNT(*) AS total FROM student
GROUP BY dept_id HAVING COUNT(*) > 1;
--  dept_id | total
-- ---------+-------
--        1 |     2
-- (1 row)

-- Subquery
SELECT MAX(marks) AS second_highest FROM student
WHERE marks < (SELECT MAX(marks) FROM student);
--  second_highest
-- ----------------
--              90
-- (1 row)

-- ===== Joins (Multiple Tables) =====

-- INNER JOIN
SELECT s.name, d.dept_name FROM student s
INNER JOIN department d ON s.dept_id = d.dept_id;
--  name  | dept_name
-- -------+-----------
--  Akash | CSE
--  Ravi  | ECE
--  Priya | CSE
--  Kiran | IT
-- (4 rows)

-- LEFT JOIN
SELECT s.name, d.dept_name FROM student s
LEFT JOIN department d ON s.dept_id = d.dept_id;
--  name  | dept_name
-- -------+-----------
--  Akash | CSE
--  Ravi  | ECE
--  Priya | CSE
--  Kiran | IT
--  Anu   |
-- (5 rows)

-- RIGHT JOIN
SELECT s.name, d.dept_name FROM student s
RIGHT JOIN department d ON s.dept_id = d.dept_id;
--  name  | dept_name
-- -------+-----------
--  Akash | CSE
--  Ravi  | ECE
--  Priya | CSE
--  Kiran | IT
--        | MECH
-- (5 rows)

-- FULL OUTER JOIN
SELECT s.id, s.name, d.dept_name FROM student s
FULL OUTER JOIN department d ON s.dept_id = d.dept_id;
--  id  | name  | dept_name
-- -----+-------+-----------
--  101 | Akash | CSE
--  102 | Ravi  | ECE
--  103 | Priya | CSE
--  104 | Kiran | IT
--  105 | Anu   |
--      |       | MECH
-- (6 rows)

-- CROSS JOIN
SELECT COUNT(*) AS combinations
FROM student CROSS JOIN department;
--  combinations
-- --------------
--            20
-- (1 row)

-- SELF JOIN
CREATE TABLE employee (
  emp_id INT PRIMARY KEY,
  emp_name VARCHAR(30), manager_id INT);
INSERT INTO employee VALUES
 (1,'Sita',NULL), (2,'Arun',1), (3,'Divya',1);
SELECT e.emp_name, m.emp_name AS manager
FROM employee e
LEFT JOIN employee m ON e.manager_id = m.emp_id;
--  emp_name | manager
-- ----------+---------
--  Sita     |
--  Arun     | Sita
--  Divya    | Sita
-- (3 rows)

-- ===== Optimized Search =====

-- Create an index for faster search
-- (indexes are supported widely but are not part of the SQL standard)
CREATE INDEX idx_dept_marks ON student(dept_id, marks);
SELECT id FROM student WHERE dept_id = 1 AND marks > 80;
--  id
-- -----
--  101
--  103
-- (2 rows)

-- ===== Update Using Key Columns =====

-- Update by primary key
UPDATE student SET marks = 96 WHERE id = 101;
SELECT id, name, marks FROM student WHERE id = 101;
--  id  | name  | marks
-- -----+-------+-------
--  101 | Akash |    96
-- (1 row)

-- Update by unique key
UPDATE student SET age = 23
WHERE email = 'ravi@example.com';
SELECT name, age FROM student WHERE id = 102;
--  name | age
-- ------+-----
--  Ravi |  23
-- (1 row)

-- Update using another table
UPDATE student SET marks = marks + 2
WHERE dept_id IN (SELECT dept_id FROM department
                  WHERE dept_name = 'CSE');
SELECT name, marks FROM student WHERE dept_id = 1;
--  name  | marks
-- -------+-------
--  Priya |    97
--  Akash |    98
-- (2 rows)

-- ===== TCL and DCL =====

-- SAVEPOINT and COMMIT
START TRANSACTION;
UPDATE student SET marks = 80 WHERE id = 102;
SAVEPOINT s1;
UPDATE student SET marks = 0 WHERE id = 104;
ROLLBACK TO SAVEPOINT s1;
COMMIT;
SELECT name, marks FROM student WHERE id IN (102,104);
--  name  | marks
-- -------+-------
--  Kiran |    65
--  Ravi  |    80
-- (2 rows)

-- ROLLBACK
START TRANSACTION;
DELETE FROM student;
ROLLBACK;
SELECT COUNT(*) AS rows_left FROM student;
--  rows_left
-- -----------
--          5
-- (1 row)

-- GRANT and REVOKE
CREATE ROLE practice_user;
GRANT SELECT, INSERT ON student TO practice_user;
REVOKE INSERT ON student FROM practice_user;

-- ===== Database Design and Normalization =====

-- Build the 3NF design
CREATE TABLE customer (
  customer_id INT PRIMARY KEY,
  name VARCHAR(50) NOT NULL, phone VARCHAR(15));
CREATE TABLE orders (
  order_id INT PRIMARY KEY,
  order_date DATE, customer_id INT NOT NULL,
  FOREIGN KEY (customer_id)
    REFERENCES customer(customer_id));
CREATE TABLE order_item (
  order_id INT, item VARCHAR(30),
  quantity INT CHECK (quantity > 0),
  PRIMARY KEY (order_id, item),
  FOREIGN KEY (order_id) REFERENCES orders(order_id));
