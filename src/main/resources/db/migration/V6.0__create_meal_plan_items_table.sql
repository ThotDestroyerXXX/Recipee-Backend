/*
┌──────────────────────▼─────────────────────────────────────────────────────┐
│                           MEAL_PLAN_ITEM                                   │
├────────────────────────────────────────────────────────────────────────────┤
│ PK │ id               BIGINT                                               │
│ FK │ meal_plan_id     BIGINT        NOT NULL → meal_plans(id)              │
│ FK │ recipe_id        BIGINT        NOT NULL → recipes(id)                 │
│    │ date             DATE           NOT NULL                              │
│    │ meal_type        VARCHAR(20)    NOT NULL                              │
│    │                                 ENUM: BREAKFAST, LUNCH, DINNER, SNACK │
│    │ servings         INTEGER        NOT NULL, DEFAULT 1                   │
│    │                                                                        │
│ IDX: idx_meal_plan_id (meal_plan_id)                                       │
│ IDX: idx_recipe_id (recipe_id)                                             │
│ IDX: idx_date_meal_type (date, meal_type)                                  │
└────────────────────────────────────────────────────────────────────────────┘
*/


CREATE TABLE meal_plan_items (
    id              BIGINT          PRIMARY KEY AUTO_INCREMENT,
    meal_plan_id    BIGINT          NOT NULL,
    recipe_id       BIGINT          NOT NULL,
    date            DATE            NOT NULL,
    meal_type       VARCHAR(20)     NOT NULL CHECK (meal_type IN ('BREAKFAST', 'LUNCH', 'DINNER', 'SNACK')),
    servings        INTEGER         NOT NULL DEFAULT 1,

    CONSTRAINT fk_meal_plan FOREIGN KEY (meal_plan_id) REFERENCES meal_plans(id),
    CONSTRAINT fk_recipe_meal_plan_item FOREIGN KEY (recipe_id) REFERENCES recipes(id)
);

CREATE INDEX idx_meal_plan_id ON meal_plan_items(meal_plan_id);
CREATE INDEX idx_recipe_id ON meal_plan_items(recipe_id);
CREATE INDEX idx_date_meal_type ON meal_plan_items(date, meal_type);