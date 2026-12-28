CREATE DATABASE IF NOT EXISTS apartment_db;
USE apartment_db;

CREATE TABLE IF NOT EXISTS users (
    user_id       INT AUTO_INCREMENT PRIMARY KEY,
    full_name     VARCHAR(100) NOT NULL,
    email         VARCHAR(100) NOT NULL UNIQUE,
    phone         VARCHAR(20),
    password_hash VARCHAR(255) NOT NULL,
    role          VARCHAR(20) NOT NULL DEFAULT 'TENANT',
    is_active     BOOLEAN DEFAULT TRUE,
    created_at    TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS units (
    unit_id       INT AUTO_INCREMENT PRIMARY KEY,
    unit_number   VARCHAR(20) NOT NULL UNIQUE,
    floor_number  INT NOT NULL,
    unit_type     VARCHAR(20) NOT NULL,
    monthly_rent  DECIMAL(10,2) NOT NULL,
    status        VARCHAR(20) DEFAULT 'AVAILABLE',
    notes         TEXT
);

CREATE TABLE IF NOT EXISTS leases (
    lease_id         INT AUTO_INCREMENT PRIMARY KEY,
    unit_id          INT NOT NULL,
    tenant_id        INT NOT NULL,
    start_date       DATE NOT NULL,
    end_date         DATE NOT NULL,
    agreed_rent      DECIMAL(10,2) NOT NULL,
    security_deposit DECIMAL(10,2) DEFAULT 0.00,
    status           VARCHAR(20) DEFAULT 'ACTIVE',
    created_at       TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (unit_id) REFERENCES units(unit_id),
    FOREIGN KEY (tenant_id) REFERENCES users(user_id)
);

CREATE TABLE IF NOT EXISTS invoices (
    invoice_id    INT AUTO_INCREMENT PRIMARY KEY,
    lease_id      INT NOT NULL,
    billing_month DATE NOT NULL,
    due_date      DATE NOT NULL,
    rent_amount   DECIMAL(10,2) NOT NULL,
    utility_fee   DECIMAL(10,2) DEFAULT 0.00,
    late_fee      DECIMAL(10,2) DEFAULT 0.00,
    total_due     DECIMAL(10,2) DEFAULT 0.00,
    status        VARCHAR(20) DEFAULT 'UNPAID',
    created_at    TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (lease_id) REFERENCES leases(lease_id)
);

CREATE TABLE IF NOT EXISTS payments (
    payment_id       INT AUTO_INCREMENT PRIMARY KEY,
    invoice_id       INT NOT NULL,
    recorded_by      INT NOT NULL,
    amount_paid      DECIMAL(10,2) NOT NULL,
    payment_method   VARCHAR(20) NOT NULL,
    reference_number VARCHAR(100),
    payment_date     TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (invoice_id) REFERENCES invoices(invoice_id),
    FOREIGN KEY (recorded_by) REFERENCES users(user_id)
);

CREATE TABLE IF NOT EXISTS maintenance_requests (
    request_id      INT AUTO_INCREMENT PRIMARY KEY,
    unit_id         INT NOT NULL,
    tenant_id       INT NOT NULL,
    assigned_to     INT NULL,
    title           VARCHAR(100) NOT NULL,
    description     TEXT NOT NULL,
    priority        VARCHAR(20) DEFAULT 'MEDIUM',
    status          VARCHAR(20) DEFAULT 'OPEN',
    resolution_note TEXT,
    created_at      TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at      TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (unit_id) REFERENCES units(unit_id),
    FOREIGN KEY (tenant_id) REFERENCES users(user_id),
    FOREIGN KEY (assigned_to) REFERENCES users(user_id)
);

CREATE TABLE IF NOT EXISTS audit_logs (
    log_id      INT AUTO_INCREMENT PRIMARY KEY,
    user_id     INT NULL,
    action      VARCHAR(100) NOT NULL,
    details     TEXT,
    created_at  TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(user_id)
);

-- Default starter accounts for first-time login testing (ADMIN, STAFF, TENANT)
INSERT IGNORE INTO users (user_id, full_name, email, phone, password_hash, role, is_active) VALUES
(1, 'System Admin', 'admin@apartment.com', '09170000001', 'pbkdf2-sha256$310000$ABEiM0RVZneImaq7zN3u/w==$93J8BAGZj5+6W/Of24a2BZEzlgSWOcQE+jHsm8b1E5M=', 'ADMIN', TRUE),
(2, 'Building Staff', 'staff@apartment.com', '09170000002', 'pbkdf2-sha256$310000$ECEyQ1RldoeYqbq73N3t7w==$2EDefpbEuq10CZCaWNNVVCzp2HfoeH5Xi+OnFpu9k3s=', 'STAFF', TRUE),
(3, 'Sample Tenant', 'tenant@apartment.com', '09170000003', 'pbkdf2-sha256$310000$/+7dzLuqmYh3ZlVEMyIRAA==$bu9r2GQHZ2stnjOwZ7oBbKRW55aT3am6k7IWhIyVKEg=', 'TENANT', TRUE);
