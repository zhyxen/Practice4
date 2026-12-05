CREATE TABLE IF NOT EXISTS employees_jdbc (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    type VARCHAR(50) NOT NULL,
    name VARCHAR(150) NOT NULL,
    position VARCHAR(100) NOT NULL,
    salary REAL NOT NULL,
    experience INTEGER NOT NULL,
    department VARCHAR(50) NOT NULL,
    extra_info VARCHAR(150)
);