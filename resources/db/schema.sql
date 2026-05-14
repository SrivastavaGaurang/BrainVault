-- BrainVault Database Schema
-- MySQL 8 / MariaDB 10.4+

CREATE DATABASE IF NOT EXISTS brainvault CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE brainvault;

-- Users table (authentication)
CREATE TABLE IF NOT EXISTS users (
  id         INT AUTO_INCREMENT PRIMARY KEY,
  username   VARCHAR(50) UNIQUE NOT NULL,
  password   VARCHAR(255) NOT NULL,  -- BCrypt hash
  role       ENUM('ADMIN','TEACHER') DEFAULT 'TEACHER',
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Students table
CREATE TABLE IF NOT EXISTS students (
  id           INT AUTO_INCREMENT PRIMARY KEY,
  roll_number  VARCHAR(20) UNIQUE NOT NULL,
  name         VARCHAR(100) NOT NULL,
  email        VARCHAR(100),
  phone        VARCHAR(15),
  dob          DATE,
  gender       ENUM('M','F','Other'),
  address      TEXT,
  department   VARCHAR(60),
  batch_year   YEAR,
  photo_path   VARCHAR(255),
  status       ENUM('ACTIVE','INACTIVE') DEFAULT 'ACTIVE',
  created_at   TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  INDEX idx_roll (roll_number),
  INDEX idx_dept (department)
);

-- Subjects table
CREATE TABLE IF NOT EXISTS subjects (
  id         INT AUTO_INCREMENT PRIMARY KEY,
  code       VARCHAR(20) UNIQUE NOT NULL,
  name       VARCHAR(100) NOT NULL,
  department VARCHAR(60),
  credits    INT DEFAULT 3
);

-- Grades table
CREATE TABLE IF NOT EXISTS grades (
  id           INT AUTO_INCREMENT PRIMARY KEY,
  student_id   INT NOT NULL,
  subject_id   INT NOT NULL,
  semester     TINYINT NOT NULL,
  marks        DECIMAL(5,2),
  max_marks    DECIMAL(5,2) DEFAULT 100,
  grade_letter VARCHAR(2),
  exam_date    DATE,
  FOREIGN KEY (student_id) REFERENCES students(id) ON DELETE CASCADE,
  FOREIGN KEY (subject_id) REFERENCES subjects(id),
  UNIQUE KEY uq_grade (student_id, subject_id, semester),
  INDEX idx_student_grade (student_id)
);

-- Attendance table
CREATE TABLE IF NOT EXISTS attendance (
  id           INT AUTO_INCREMENT PRIMARY KEY,
  student_id   INT NOT NULL,
  subject_id   INT NOT NULL,
  date         DATE NOT NULL,
  status       ENUM('PRESENT','ABSENT','LATE') NOT NULL,
  FOREIGN KEY (student_id) REFERENCES students(id) ON DELETE CASCADE,
  FOREIGN KEY (subject_id) REFERENCES subjects(id),
  UNIQUE KEY uq_attendance (student_id, subject_id, date),
  INDEX idx_student_att (student_id)
);

-- Default admin user (password: "password")
INSERT IGNORE INTO users (username, password, role) VALUES
  ('admin', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'ADMIN');
