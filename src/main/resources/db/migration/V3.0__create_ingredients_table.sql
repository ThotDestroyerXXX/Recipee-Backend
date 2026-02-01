/*
┌──────────────────────▼──────────────────────────────────────────────────────┐
│                              INGREDIENT                                     │
├─────────────────────────────────────────────────────────────────────────────┤
│ PK │ id                  BIGINT                                             │
│ FK │ user_id             BIGINT       NOT NULL → users(id)                  │
│    │ name                VARCHAR(200) NOT NULL                              │
│    │ created_at          TIMESTAMP    NOT NULL                              │
│    │                                                                        │
└──────────────────────┬──────────────────────────────────────────────────────┘
*/

CREATE TABLE ingredients (
    id          BIGINT          AUTO_INCREMENT PRIMARY KEY,
    user_id     BIGINT          NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    name        VARCHAR(200)    NOT NULL,
    created_at  TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP
);