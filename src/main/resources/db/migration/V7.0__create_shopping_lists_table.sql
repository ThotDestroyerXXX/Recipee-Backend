/*
┌────────────────────────────────────────────────────────────────────────────┐
│                           SHOPPING_LIST                                    │
├────────────────────────────────────────────────────────────────────────────┤
│ PK │ id                 BIGINT                                             │
│ FK │ user_id            BIGINT        NOT NULL → users(id)                 │
│    │ name               VARCHAR(200)  NOT NULL                             │
│    │ week_start_date    DATE          NULL (if generated from meal plan)   │
│    │ created_at         TIMESTAMP     NOT NULL                             │
│    │ updated_at         TIMESTAMP     NOT NULL                             │
│    │                                                                        │
│ IDX: idx_user_id (user_id)                                                 │
│ IDX: idx_week_start_date (week_start_date)                                 │
└──────────────────────┬─────────────────────────────────────────────────────┘
*/

CREATE TABLE shopping_lists (
    id              BIGINT          PRIMARY KEY AUTO_INCREMENT,
    user_id         BIGINT          NOT NULL,
    meal_plan_id    BIGINT          DEFAULT NULL,
    name            VARCHAR(200)    NOT NULL,
    week_start_date DATE,
    created_at      TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    CONSTRAINT fk_user_shopping_list FOREIGN KEY (user_id) REFERENCES users(id),
    CONSTRAINT fk_meal_plan_shopping_list FOREIGN KEY (meal_plan_id) REFERENCES meal_plans(id)
);

CREATE INDEX idx_user_id ON shopping_lists(user_id);
CREATE INDEX idx_week_start_date ON shopping_lists(week_start_date);
CREATE INDEX idx_meal_plan_id ON shopping_lists(meal_plan_id);