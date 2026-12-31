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
