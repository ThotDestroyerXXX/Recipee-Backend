/*
┌──────────────────────▼──────────────────────────────────────────────────────┐
│                                 RECIPE                                      │
├─────────────────────────────────────────────────────────────────────────────┤
│ PK │ id                 BIGINT                                              │
│ FK │ user_id            BIGINT        NOT NULL → users(id)                  │
│    │ name               VARCHAR(200)  NOT NULL                              │
│    │ description        TEXT                                                │
│    │ prep_time          INTEGER       (minutes)                             │
│    │ cook_time          INTEGER       (minutes)                             │
│    │ servings           INTEGER       NOT NULL, DEFAULT 1                   │
│    │ image_file_name    VARCHAR(255)                                        │
│    │ instructions       JSON          (array of steps)                      │
│    │ created_at         TIMESTAMP     NOT NULL                              │
│    │ updated_at         TIMESTAMP     NOT NULL                              │
│    │                                                                        │
│ IDX: idx_user_id (user_id)                                                  │
│ IDX: idx_created_at (created_at)                                            │
└──────────────────────┬──────────────────────────────────────────────────────┘
*/

CREATE TABLE recipes (
    id              BIGINT          PRIMARY KEY AUTO_INCREMENT,
    user_id         BIGINT          NOT NULL,
    name            VARCHAR(200)    NOT NULL,
    description     TEXT,
    prep_time       INTEGER,
    cook_time       INTEGER,
    servings        INTEGER         NOT NULL DEFAULT 1,
    image_file_name VARCHAR(255),
    instructions    JSON,
    created_at      TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    CONSTRAINT fk_user FOREIGN KEY (user_id) REFERENCES users(id)
);

CREATE INDEX idx_user_id ON recipes(user_id);
CREATE INDEX idx_created_at ON recipes(created_at);