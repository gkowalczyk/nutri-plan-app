
CREATE TABLE pantry_items (
                              id UUID PRIMARY KEY,
                              user_id VARCHAR(255) NOT NULL,
                              food_product_id UUID NOT NULL,
                              food_product_name VARCHAR(150) NOT NULL,
                              grams NUMERIC(8, 2) NOT NULL CHECK (grams >= 0),
                              CONSTRAINT uq_pantry_items_user_product
                                  UNIQUE (user_id, food_product_id)
);