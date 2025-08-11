use mediahub_user_auth;

CREATE TABLE users (
	user_id VARCHAR(50) PRIMARY KEY,
    email VARCHAR(50) NOT NULL UNIQUE CHECK (CHAR_LENGTH(email) >= 5),
    password VARCHAR(255) NOT NULL CHECK (CHAR_LENGTH(password) >= 8),
    role ENUM('ADMIN', 'USER') NOT NULL,
    created_at DATETIME NOT NULL,
    updated_at DATETIME NOT NULL
);