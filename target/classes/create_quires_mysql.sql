CREATE TABLE users (
   id INT AUTO_INCREMENT PRIMARY KEY,
   name VARCHAR(100),
   email VARCHAR(150),
   master_hash VARCHAR(255)
);

CREATE TABLE security_questions (
    id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT,
    question VARCHAR(255),
    answer_hash VARCHAR(255)
);

CREATE TABLE vault_entries (
   id INT AUTO_INCREMENT PRIMARY KEY,
   user_id INT,
   account_name VARCHAR(150),
   username VARCHAR(150),
   email VARCHAR(150),
   password_enc VARCHAR(255),
   url VARCHAR(255),
   category VARCHAR(100),
   created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
   updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

CREATE TABLE verification_codes (
    id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT,
    code VARCHAR(10),
    purpose VARCHAR(50),
    expires_at BIGINT,
    used BOOLEAN
);

CREATE TABLE audit_log (
   id INT AUTO_INCREMENT PRIMARY KEY,
   user_id INT,
   action VARCHAR(255),
   timestamp TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
