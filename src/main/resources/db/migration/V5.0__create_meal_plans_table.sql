/*
┌────────────────────────────────────────────────────────────────────────────┐
│                              MEAL_PLAN                                     │
├────────────────────────────────────────────────────────────────────────────┤
│ PK │ id                BIGINT                                              │
│ FK │ user_id           BIGINT        NOT NULL → users(id)                  │
│    │ week_start_date   DATE          NOT NULL (Monday of week)             │
│    │ created_at        TIMESTAMP     NOT NULL                              │
│    │ updated_at        TIMESTAMP     NOT NULL                              │
│    │                                                                        │
│ IDX: idx_user_week (user_id, week_start_date)                              │
│ UK:  uk_user_week (user_id, week_start_date) UNIQUE                        │
│      (One meal plan per user per week)                                     │
└──────────────────────┬─────────────────────────────────────────────────────┘
*/

CREATE TABLE meal_plans (
    id              BIGINT          PRIMARY KEY AUTO_INCREMENT,
    user_id         BIGINT          NOT NULL,
    week_start_date DATE            NOT NULL,
    created_at      TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    CONSTRAINT fk_user_meal_plan FOREIGN KEY (user_id) REFERENCES users(id)
);

CREATE INDEX idx_user_week ON meal_plans(user_id, week_start_date);
CREATE UNIQUE INDEX uk_user_week ON meal_plans(user_id, week_start_date);