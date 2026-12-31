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
