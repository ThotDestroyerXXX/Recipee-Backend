/*
┌──────────────────────▼─────────────────────────────────────────────────────┐
│                        SHOPPING_LIST_ITEM                                  │
├────────────────────────────────────────────────────────────────────────────┤
│ PK │ id                  BIGINT                                            │
│ FK │ shopping_list_id    BIGINT        NOT NULL → shopping_lists(id)       │
│ FK │ ingredient_id       BIGINT        NOT NULL → ingredients(id)          │
│    │ quantity            DOUBLE        NOT NULL                            │
│    │ unit                VARCHAR(50)                                       │
│    │ is_checked          BOOLEAN       NOT NULL, DEFAULT false             │
│    │                                                                        │
│ IDX: idx_shopping_list_id (shopping_list_id)                               │
│ IDX: idx_ingredient_id (ingredient_id)                                     │
│ IDX: idx_is_checked (is_checked)                                           │
└────────────────────────────────────────────────────────────────────────────┘
*/

CREATE TABLE shopping_list_items (
    id                  BIGINT          PRIMARY KEY AUTO_INCREMENT,
    shopping_list_id    BIGINT          NOT NULL,
    ingredient_id       BIGINT          NOT NULL,
    quantity            DOUBLE          NOT NULL,
    unit                VARCHAR(50),
    is_checked          BOOLEAN         NOT NULL DEFAULT false,
    
    CONSTRAINT fk_shopping_list FOREIGN KEY (shopping_list_id) REFERENCES shopping_lists(id),
    CONSTRAINT fk_ingredient_shopping_list_item FOREIGN KEY (ingredient_id) REFERENCES ingredients(id)
);

CREATE INDEX idx_shopping_list_id ON shopping_list_items(shopping_list_id);
CREATE INDEX idx_ingredient_id ON shopping_list_items(ingredient_id);
CREATE INDEX idx_is_checked ON shopping_list_items(is_checked);