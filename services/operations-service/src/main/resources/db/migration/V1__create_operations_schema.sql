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
