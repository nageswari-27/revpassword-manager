CREATE TABLE users (
    id NUMBER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    name VARCHAR2(100),
    email VARCHAR2(150),
    master_hash VARCHAR2(255)
);

CREATE TABLE security_questions (
    id NUMBER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    user_id NUMBER,
    question VARCHAR2(255),
    answer_hash VARCHAR2(255)
);


CREATE TABLE vault_entries (
    id NUMBER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    user_id NUMBER,
    account_name VARCHAR2(150),
    username VARCHAR2(150),
    email VARCHAR2(150),
    password_enc VARCHAR2(255),
    url VARCHAR2(255),
    category VARCHAR2(100),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP
);


CREATE TABLE verification_codes (
    id NUMBER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    user_id NUMBER NOT NULL,
    code VARCHAR2(10) NOT NULL,
    purpose VARCHAR2(50) NOT NULL,
    expires_at NUMBER(19) NOT NULL,
    used CHAR(1) DEFAULT 'N' NOT NULL,
    CONSTRAINT chk_verification_used CHECK (used IN ('Y','N'))
);


CREATE TABLE audit_log (
    id NUMBER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    user_id NUMBER,
    action_desc VARCHAR2(255),
    timestamp TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
