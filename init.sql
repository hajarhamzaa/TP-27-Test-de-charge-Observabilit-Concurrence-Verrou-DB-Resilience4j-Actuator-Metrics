-- Database initialization script
CREATE DATABASE IF NOT EXISTS tp_library;
USE tp_library;

-- Books table
CREATE TABLE IF NOT EXISTS books (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(255) NOT NULL,
    author VARCHAR(255) NOT NULL,
    stock INT NOT NULL DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CHECK (stock >= 0)
);

-- Insert sample data
INSERT INTO books (title, author, stock) VALUES
('Sample Book 1', 'Author 1', 5),
('Sample Book 2', 'Author 2', 3),
('Sample Book 3', 'Author 3', 8);
