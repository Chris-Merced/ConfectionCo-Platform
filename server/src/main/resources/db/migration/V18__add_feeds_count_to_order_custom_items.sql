-- Custom cakes have no fixed size, so the customer instead specifies how many
-- people the cake should feed (1-100). Only required for CAKE items;
-- application logic enforces this per item type.
ALTER TABLE order_custom_items
    ADD COLUMN feeds_count INT CHECK (feeds_count IS NULL OR (feeds_count BETWEEN 1 AND 100));
