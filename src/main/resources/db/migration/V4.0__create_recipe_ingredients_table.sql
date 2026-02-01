/*
┌──────────────────────▼──────────────────────────────────────────────────────┐
│                          RECIPE_INGREDIENT                                  │
│                          (Join Table)                                       │
├─────────────────────────────────────────────────────────────────────────────┤
│ PK │ id               BIGINT                                                │
│ FK │ recipe_id        BIGINT        NOT NULL → recipes(id)                  │
│ FK │ ingredient_id    BIGINT        NOT NULL → ingredients(id)              │
│    │ quantity         DOUBLE        NOT NULL                                │
│    │ unit             VARCHAR(50)                                           │
│    │                                                                         │
│ IDX: idx_recipe_id (recipe_id)                                              │
│ IDX: idx_ingredient_id (ingredient_id)                                      │
└──────────────────────┬──────────────────────────────────────────────────────┘
*/

CREATE TABLE recipe_ingredients (
    id              BIGINT          PRIMARY KEY AUTO_INCREMENT,
    recipe_id       BIGINT          NOT NULL,
    ingredient_id   BIGINT          NOT NULL,
    quantity        DOUBLE          PRECISION NOT NULL,
    unit            VARCHAR(50),

    CONSTRAINT fk_recipe FOREIGN KEY (recipe_id) REFERENCES recipes(id),
    CONSTRAINT fk_ingredient FOREIGN KEY (ingredient_id) REFERENCES ingredients(id)
);

CREATE INDEX idx_recipe_id ON recipe_ingredients(recipe_id);
CREATE INDEX idx_ingredient_id ON recipe_ingredients(ingredient_id);