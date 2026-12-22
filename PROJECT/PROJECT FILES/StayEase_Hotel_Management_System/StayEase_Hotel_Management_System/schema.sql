-- Optional JDBC Database Schema for StayEase Hotel Management System
-- (The application runs out-of-the-box using FileStorageService CSV persistence in data/)

CREATE TABLE IF NOT EXISTS rooms (
    room_number VARCHAR(10) PRIMARY KEY,
    room_type VARCHAR(20) NOT NULL,
    base_rate DECIMAL(10, 2) NOT NULL,
    under_maintenance BOOLEAN NOT NULL DEFAULT FALSE
);

CREATE TABLE IF NOT EXISTS guests (
    guest_id VARCHAR(10) PRIMARY KEY,
    full_name VARCHAR(100) NOT NULL,
    phone VARCHAR(20) NOT NULL,
    email VARCHAR(120) NOT NULL
);

CREATE TABLE IF NOT EXISTS staff (
    staff_id VARCHAR(10) PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    role VARCHAR(50) NOT NULL,
    shift VARCHAR(20) NOT NULL
);

CREATE TABLE IF NOT EXISTS reservations (
    reservation_id VARCHAR(12) PRIMARY KEY,
    guest_id VARCHAR(10) NOT NULL REFERENCES guests(guest_id),
    room_number VARCHAR(10) NOT NULL REFERENCES rooms(room_number),
    check_in DATE NOT NULL,
    check_out DATE NOT NULL,
    status VARCHAR(20) NOT NULL,
    CHECK (check_out > check_in)
);

CREATE TABLE IF NOT EXISTS invoices (
    invoice_id VARCHAR(12) PRIMARY KEY,
    reservation_id VARCHAR(12) NOT NULL REFERENCES reservations(reservation_id),
    guest_id VARCHAR(10) NOT NULL REFERENCES guests(guest_id),
    room_number VARCHAR(10) NOT NULL REFERENCES rooms(room_number),
    nights INT NOT NULL,
    room_tariff_total DECIMAL(10, 2) NOT NULL,
    extra_service_charges DECIMAL(10, 2) NOT NULL,
    grand_total DECIMAL(10, 2) NOT NULL,
    payment_method VARCHAR(20) NOT NULL,
    issued_date DATE NOT NULL
);
