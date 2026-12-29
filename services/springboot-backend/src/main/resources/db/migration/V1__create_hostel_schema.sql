CREATE TABLE user_accounts (
    id UUID PRIMARY KEY,
    name VARCHAR(120) NOT NULL,
    email VARCHAR(254) NOT NULL UNIQUE,
    phone VARCHAR(40),
    password_hash VARCHAR(100) NOT NULL,
    role VARCHAR(20) NOT NULL
);

CREATE TABLE rooms (
    room_number VARCHAR(30) PRIMARY KEY,
    room_type VARCHAR(80) NOT NULL,
    capacity INTEGER NOT NULL,
    occupied INTEGER NOT NULL,
    price DECIMAL(12, 2) NOT NULL,
    version BIGINT NOT NULL DEFAULT 0
);

CREATE TABLE bookings (
    booking_id VARCHAR(50) PRIMARY KEY,
    guest_name VARCHAR(120) NOT NULL,
    guest_id VARCHAR(50),
    email VARCHAR(254) NOT NULL,
    room_number VARCHAR(30) NOT NULL,
    check_in_date DATE NOT NULL,
    check_out_date DATE,
    stay_type VARCHAR(50) NOT NULL,
    booking_status VARCHAR(30) NOT NULL,
    due_date DATE,
    total_amount DECIMAL(12, 2) NOT NULL,
    paid_amount DECIMAL(12, 2) NOT NULL,
    due_amount DECIMAL(12, 2) NOT NULL,
    version BIGINT NOT NULL DEFAULT 0
);

CREATE INDEX idx_bookings_email ON bookings (email);
CREATE INDEX idx_bookings_room_number ON bookings (room_number);

CREATE TABLE booking_payments (
    payment_id VARCHAR(50) PRIMARY KEY,
    booking_id VARCHAR(50) NOT NULL,
    amount DECIMAL(12, 2) NOT NULL,
    paid_at DATE NOT NULL,
    method VARCHAR(40) NOT NULL,
    reference VARCHAR(120),
    CONSTRAINT fk_booking_payments_booking
        FOREIGN KEY (booking_id) REFERENCES bookings (booking_id) ON DELETE CASCADE
);

CREATE TABLE guests (
    guest_id VARCHAR(50) PRIMARY KEY,
    guest_name VARCHAR(120) NOT NULL,
    email VARCHAR(254) NOT NULL,
    phone VARCHAR(40),
    check_in_date DATE,
    check_out_date DATE,
    aadhaar_number VARCHAR(24),
    organization VARCHAR(120),
    emergency_contact_name VARCHAR(120),
    emergency_contact_phone VARCHAR(40),
    address VARCHAR(500),
    stay_type VARCHAR(50),
    status VARCHAR(30) NOT NULL,
    version BIGINT NOT NULL DEFAULT 0
);

CREATE INDEX idx_guests_email ON guests (email);

CREATE TABLE complaints (
    complaint_id VARCHAR(50) PRIMARY KEY,
    user_email VARCHAR(254) NOT NULL,
    guest_name VARCHAR(120) NOT NULL,
    category VARCHAR(80) NOT NULL,
    priority VARCHAR(20) NOT NULL,
    description VARCHAR(2000) NOT NULL,
    room_number VARCHAR(30),
    status VARCHAR(30) NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    assigned_to VARCHAR(120),
    version BIGINT NOT NULL DEFAULT 0
);

CREATE INDEX idx_complaints_user_email ON complaints (user_email);

CREATE TABLE housekeeping_tasks (
    task_id VARCHAR(50) PRIMARY KEY,
    room_number VARCHAR(30) NOT NULL,
    task_type VARCHAR(80) NOT NULL,
    description VARCHAR(1000) NOT NULL,
    priority VARCHAR(20) NOT NULL,
    status VARCHAR(30) NOT NULL,
    assigned_to VARCHAR(120),
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    version BIGINT NOT NULL DEFAULT 0
);

CREATE TABLE notifications (
    notification_id VARCHAR(50) PRIMARY KEY,
    channel VARCHAR(20) NOT NULL,
    phone VARCHAR(40) NOT NULL,
    message VARCHAR(1600) NOT NULL,
    provider_message_id VARCHAR(40) NOT NULL,
    status VARCHAR(20) NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL
);
