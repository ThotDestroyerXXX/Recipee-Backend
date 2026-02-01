/*
┌─────────────────────────────────────────────────────────────────────────────┐
│                                   USER                                      │
├─────────────────────────────────────────────────────────────────────────────┤
│ PK │ id            BIGINT                                                   │
│    │ email         VARCHAR(255)     UNIQUE, NOT NULL                        │
│    │ password      VARCHAR(255)     NOT NULL (BCrypt hashed)                │
│    │ name          VARCHAR(100)     NOT NULL                                │
│    │ created_at    TIMESTAMP        NOT NULL                                │
│    │ updated_at    TIMESTAMP        NOT NULL                                │
└──────────────────────┬──────────────────────────────────────────────────────┘
*/

CREATE TABLE users (
    id          BIGINT          AUTO_INCREMENT PRIMARY KEY,
    email       VARCHAR(255)    NOT NULL UNIQUE,
    password    VARCHAR(255)    NOT NULL,
    name        VARCHAR(100)    NOT NULL,
    created_at  TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at  TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_email ON users(email);