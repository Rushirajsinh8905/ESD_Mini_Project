-- Run order: 1) create_placement.sql  2) alter_placement.sql  3) insert_placement.sql
-- Non-destructive: this script never drops an existing database.
CREATE DATABASE IF NOT EXISTS placement_db;
USE placement_db;

CREATE TABLE IF NOT EXISTS Departments (
    department_id BIGINT NOT NULL AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL,
    capacity INT NOT NULL,
    PRIMARY KEY (department_id)
);

CREATE TABLE IF NOT EXISTS Employees (
    employee_id BIGINT NOT NULL AUTO_INCREMENT,
    first_name VARCHAR(100) NOT NULL,
    last_name VARCHAR(100),
    email VARCHAR(255) NOT NULL,
    title VARCHAR(100),
    department_id BIGINT NOT NULL,
    PRIMARY KEY (employee_id)
);

CREATE TABLE IF NOT EXISTS Domains (
    domain_id BIGINT NOT NULL AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL,
    PRIMARY KEY (domain_id)
);

CREATE TABLE IF NOT EXISTS Specialisation (
    specialisation_id BIGINT NOT NULL AUTO_INCREMENT,
    code VARCHAR(30) NOT NULL,
    name VARCHAR(120) NOT NULL,
    domain_id BIGINT NOT NULL,
    PRIMARY KEY (specialisation_id)
);

CREATE TABLE IF NOT EXISTS Students (
    student_id BIGINT NOT NULL AUTO_INCREMENT,
    roll_number VARCHAR(30) NOT NULL,
    first_name VARCHAR(100) NOT NULL,
    last_name VARCHAR(100),
    email VARCHAR(255) NOT NULL,
    cgpa DECIMAL(4,2) NOT NULL,
    graduation_year INT NOT NULL,
    domain_id BIGINT NOT NULL,
    specialisation_id BIGINT NOT NULL,
    PRIMARY KEY (student_id)
);

CREATE TABLE IF NOT EXISTS Organisations (
    id BIGINT NOT NULL AUTO_INCREMENT,
    name VARCHAR(160) NOT NULL,
    address VARCHAR(500),
    PRIMARY KEY (id)
);

CREATE TABLE IF NOT EXISTS Placement (
    id BIGINT NOT NULL AUTO_INCREMENT,
    organisation_id BIGINT NOT NULL,
    profile VARCHAR(160) NOT NULL,
    description TEXT NOT NULL,
    intake INT NOT NULL,
    minimum_grade DECIMAL(4,2) NOT NULL,
    deadline DATE NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'OPEN',
    version BIGINT NOT NULL DEFAULT 0,
    PRIMARY KEY (id)
);

-- One row expresses one offer criterion: either one domain or one specialisation.
-- An offer with no Placement_Filter rows is open to every domain and specialisation.
CREATE TABLE IF NOT EXISTS Placement_Filter (
    id BIGINT NOT NULL AUTO_INCREMENT,
    placement_id BIGINT NOT NULL,
    specialisation_id BIGINT NULL,
    domain_id BIGINT NULL,
    PRIMARY KEY (id)
);

CREATE TABLE IF NOT EXISTS Placement_Student (
    id BIGINT NOT NULL AUTO_INCREMENT,
    placement_id BIGINT NOT NULL,
    student_id BIGINT NOT NULL,
    cv_application VARCHAR(600) NOT NULL,
    about VARCHAR(2000) NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'APPLIED',
    comments VARCHAR(1000),
    applied_at DATETIME NOT NULL,
    version BIGINT NOT NULL DEFAULT 0,
    PRIMARY KEY (id)
);
