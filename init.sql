-- Smart Campus Placement Portal - Database Initialization Script
-- This script sets up the database schema for production deployment

-- Create database if not exists
CREATE DATABASE IF NOT EXISTS placement_portal;
USE placement_portal;

-- =============================================
-- Role Table
-- =============================================
CREATE TABLE IF NOT EXISTS roles (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(50) NOT NULL UNIQUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

INSERT IGNORE INTO roles (name) VALUES ('STUDENT'), ('COMPANY'), ('ADMIN');

-- =============================================
-- Students Table
-- =============================================
CREATE TABLE IF NOT EXISTS students (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(100) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    role VARCHAR(20) DEFAULT 'STUDENT',
    resume_path VARCHAR(255),
    is_verified BOOLEAN DEFAULT FALSE,
    verification_token VARCHAR(255),
    token_expiry_time TIMESTAMP NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    INDEX idx_email (email),
    INDEX idx_verification_token (verification_token),
    INDEX idx_is_verified (is_verified)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- =============================================
-- Companies Table
-- =============================================
CREATE TABLE IF NOT EXISTS companies (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(100) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    role VARCHAR(20) DEFAULT 'COMPANY',
    is_verified BOOLEAN DEFAULT FALSE,
    verification_token VARCHAR(255),
    token_expiry_time TIMESTAMP NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    INDEX idx_email (email),
    INDEX idx_verification_token (verification_token),
    INDEX idx_is_verified (is_verified)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- =============================================
-- Jobs Table
-- =============================================
CREATE TABLE IF NOT EXISTS jobs (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(150) NOT NULL,
    description LONGTEXT NOT NULL,
    location VARCHAR(100) NOT NULL,
    salary DECIMAL(10, 2),
    company_id BIGINT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    FOREIGN KEY (company_id) REFERENCES companies(id) ON DELETE CASCADE,
    INDEX idx_company_id (company_id),
    INDEX idx_title (title),
    INDEX idx_location (location),
    FULLTEXT INDEX ft_search (title, description)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- =============================================
-- Applications Table
-- =============================================
CREATE TABLE IF NOT EXISTS applications (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    student_id BIGINT NOT NULL,
    job_id BIGINT NOT NULL,
    status VARCHAR(50) DEFAULT 'APPLIED',
    resume_path VARCHAR(255),
    applied_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    UNIQUE KEY unique_student_job (student_id, job_id),
    FOREIGN KEY (student_id) REFERENCES students(id) ON DELETE CASCADE,
    FOREIGN KEY (job_id) REFERENCES jobs(id) ON DELETE CASCADE,
    INDEX idx_student_id (student_id),
    INDEX idx_job_id (job_id),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- =============================================
-- Admin User (Optional - for management)
-- =============================================
-- This is an example admin account. Change password in production!
-- Password: admin123 (bcrypt encoded)
INSERT IGNORE INTO students (name, email, password, role, is_verified, created_at) VALUES
('Admin', 'admin@campus.com', '$2a$10$SlVZQbwJ8Z8kCe4LZ7Z.e.G3Z3Z3Z3Z3Z3Z3Z3Z3Z3Z3Z3Z3Z3Z', 'ADMIN', TRUE, NOW());

-- =============================================
-- Create Indexes for Performance
-- =============================================
CREATE INDEX idx_jobs_salary ON jobs(salary);
CREATE INDEX idx_applications_created_date ON applications(applied_at);

-- =============================================
-- Create Views for Common Queries
-- =============================================

-- View: Job Listings with Company Info
CREATE OR REPLACE VIEW v_job_listings AS
SELECT 
    j.id,
    j.title,
    j.description,
    j.location,
    j.salary,
    c.name as company_name,
    c.email as company_email,
    j.created_at,
    COUNT(a.id) as application_count
FROM jobs j
LEFT JOIN companies c ON j.company_id = c.id
LEFT JOIN applications a ON j.id = a.job_id
GROUP BY j.id, j.title, j.description, j.location, j.salary, c.name, c.email, j.created_at;

-- View: Student Application Status
CREATE OR REPLACE VIEW v_student_applications AS
SELECT 
    a.id,
    s.name as student_name,
    s.email as student_email,
    j.title as job_title,
    c.name as company_name,
    a.status,
    a.applied_at
FROM applications a
LEFT JOIN students s ON a.student_id = s.id
LEFT JOIN jobs j ON a.job_id = j.id
LEFT JOIN companies c ON j.company_id = c.id
ORDER BY a.applied_at DESC;

-- =============================================
-- Create Stored Procedures (Optional)
-- =============================================

-- Procedure: Get Available Jobs with Filters
DELIMITER //
CREATE PROCEDURE IF NOT EXISTS sp_get_available_jobs(
    IN p_title VARCHAR(150),
    IN p_location VARCHAR(100),
    IN p_min_salary DECIMAL(10, 2),
    IN p_max_salary DECIMAL(10, 2),
    IN p_page INT,
    IN p_size INT
)
BEGIN
    DECLARE v_offset INT DEFAULT (p_page * p_size);
    
    SELECT 
        j.id,
        j.title,
        j.description,
        j.location,
        j.salary,
        c.name as company_name
    FROM jobs j
    LEFT JOIN companies c ON j.company_id = c.id
    WHERE 
        (p_title IS NULL OR j.title LIKE CONCAT('%', p_title, '%'))
        AND (p_location IS NULL OR j.location LIKE CONCAT('%', p_location, '%'))
        AND (p_min_salary IS NULL OR j.salary >= p_min_salary)
        AND (p_max_salary IS NULL OR j.salary <= p_max_salary)
    LIMIT p_size OFFSET v_offset;
END //
DELIMITER ;

-- =============================================
-- Permissions Management
-- =============================================

-- Create application user for backend connection
-- This user has limited permissions for security
GRANT SELECT, INSERT, UPDATE, DELETE ON placement_portal.* TO 'placement'@'%' IDENTIFIED BY 'placement123';
FLUSH PRIVILEGES;

-- =============================================
-- End of Initialization Script
-- =============================================
