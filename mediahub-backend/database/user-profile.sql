use mediahub_user_profile;

CREATE TABLE user_profiles (
    user_id VARCHAR(50) PRIMARY KEY,
    first_name VARCHAR(20) NOT NULL CHECK (CHAR_LENGTH(first_name) >= 2),
    last_name VARCHAR(20) NOT NULL CHECK (CHAR_LENGTH(last_name) >= 2),
    user_name VARCHAR(100) NOT NULL UNIQUE CHECK (CHAR_LENGTH(user_name) BETWEEN 4 AND 50),
    email VARCHAR(50) NOT NULL UNIQUE CHECK (CHAR_LENGTH(email) >= 5),
    age INT NOT NULL CHECK (age >= 7),
    images_id varchar(255) ,
    created_at DATETIME NOT NULL,
    updated_at DATETIME NOT NULL
);