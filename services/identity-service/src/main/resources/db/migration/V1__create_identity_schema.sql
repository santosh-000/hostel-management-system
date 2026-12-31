CREATE TABLE user_accounts (
    id UUID PRIMARY KEY,
    name VARCHAR(120) NOT NULL,
    email VARCHAR(254) NOT NULL UNIQUE,
    phone VARCHAR(40),
    password_hash VARCHAR(100) NOT NULL,
    role VARCHAR(20) NOT NULL
);
