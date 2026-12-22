-- PharmaTrack MySQL 8.0 Schema
CREATE DATABASE IF NOT EXISTS pharmatrack
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE pharmatrack;

CREATE TABLE IF NOT EXISTS users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(60) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    full_name VARCHAR(120) NOT NULL,
    email VARCHAR(120) NOT NULL,
    role VARCHAR(30) NOT NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at DATETIME NOT NULL
);

CREATE TABLE IF NOT EXISTS products (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    product_code VARCHAR(40) NOT NULL UNIQUE,
    name VARCHAR(150) NOT NULL,
    category VARCHAR(80) NOT NULL,
    dosage_form VARCHAR(60) NOT NULL,
    strength VARCHAR(60) NOT NULL,
    manufacturer VARCHAR(120) NOT NULL,
    storage_condition VARCHAR(120) NOT NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at DATETIME NOT NULL,
    updated_at DATETIME NOT NULL
);

CREATE TABLE IF NOT EXISTS batches (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    batch_number VARCHAR(60) NOT NULL UNIQUE,
    product_id BIGINT NOT NULL,
    quantity INT NOT NULL,
    manufacturing_date DATE NOT NULL,
    expiry_date DATE NOT NULL,
    facility VARCHAR(120) NOT NULL,
    status VARCHAR(30) NOT NULL,
    distribution_status VARCHAR(30) NOT NULL,
    last_inspected_by VARCHAR(60),
    last_inspected_at DATETIME,
    created_at DATETIME NOT NULL,
    updated_at DATETIME NOT NULL,
    CONSTRAINT fk_batches_product FOREIGN KEY (product_id) REFERENCES products(id)
);

CREATE TABLE IF NOT EXISTS quality_inspections (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    batch_id BIGINT NOT NULL,
    inspector_username VARCHAR(60) NOT NULL,
    inspector_name VARCHAR(120) NOT NULL,
    result VARCHAR(20) NOT NULL,
    potency_pass BOOLEAN NOT NULL,
    packaging_pass BOOLEAN NOT NULL,
    visual_pass BOOLEAN NOT NULL,
    remarks VARCHAR(500),
    inspected_at DATETIME NOT NULL,
    CONSTRAINT fk_inspections_batch FOREIGN KEY (batch_id) REFERENCES batches(id)
);

CREATE TABLE IF NOT EXISTS complaints (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    complaint_code VARCHAR(40) NOT NULL UNIQUE,
    product_id BIGINT NOT NULL,
    batch_id BIGINT NULL,
    severity VARCHAR(20) NOT NULL,
    reported_by VARCHAR(120) NOT NULL,
    description VARCHAR(600) NOT NULL,
    status VARCHAR(30) NOT NULL,
    resolution_notes VARCHAR(500),
    created_at DATETIME NOT NULL,
    updated_at DATETIME NOT NULL,
    CONSTRAINT fk_complaints_product FOREIGN KEY (product_id) REFERENCES products(id),
    CONSTRAINT fk_complaints_batch FOREIGN KEY (batch_id) REFERENCES batches(id)
);

CREATE TABLE IF NOT EXISTS audit_logs (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    actor_username VARCHAR(60) NOT NULL,
    actor_role VARCHAR(30) NOT NULL,
    entity_type VARCHAR(50) NOT NULL,
    entity_ref VARCHAR(80) NOT NULL,
    action VARCHAR(60) NOT NULL,
    previous_value VARCHAR(255),
    new_value VARCHAR(255),
    details VARCHAR(500),
    created_at DATETIME NOT NULL
);
