CREATE TABLE employees (
    id INT PRIMARY KEY,
    name VARCHAR(50),
    department VARCHAR(50),
    salary DECIMAL(10,2)
);

INSERT INTO employees
    (id, name, department, salary)
VALUES
    (1, 'Prathamesh Nagpure', 'IT', 75000.00);
SELECT name, salary
FROM employees
WHERE department = 'IT' AND salary > 70000;

UPDATE employees SET salary = 76000 WHERE name = 'John Doe';

DELETE FROM employees WHERE name = 'Jane Smith';