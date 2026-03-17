INSERT INTO menu_category (name, display_order) VALUES ('PIZZA', 0);
INSERT INTO menu_category (name, display_order) VALUES ('SIDES', 1);
INSERT INTO menu_category (name, display_order) VALUES ('DRINKS', 2);

INSERT INTO menu_item (name, description, price, calories, menucategory_id, stock) VALUES ('Loaded Fries', 'Crispy golden fries lightly salted and served hot', 7, 250, 2, 5);
INSERT INTO menu_item (name, description, price, calories, menucategory_id, stock) VALUES ('Sweet Potato Fries', 'Crispy on the outside soft on the inside with a subtle natural sweetness', 7, 350, 2, 5);
INSERT INTO menu_item (name, description, price, calories, menucategory_id, stock) values ('Margherita', 'Classic tomato sauce mozzerella and fresh basil', 12, 550, 1, 5);
INSERT INTO menu_item (name, description, price, calories, menucategory_id, stock) values ('Pepperoni', 'Tomato sauce mozzerella and spicy pepperoni', 12, 550, 1, 5);
INSERT INTO menu_item (name, description, price, calories, menucategory_id, stock) values ('BBQ Chicken', 'BBQ sauce topped with grilled chicken and mozzerella', 12, 550, 1, 5);
INSERT INTO menu_item (name, description, price, calories, menucategory_id, stock) values ('Lemonade', 'Freshly squeezed lemons to make the classic drink', 3, 10, 3, 5);
INSERT INTO menu_item (name, description, price, calories, menucategory_id, stock) values ('Sparkling water', 'Carbonated water', 3, 2, 3, 5);

INSERT INTO allergen (name) VALUES ('Dairy');
INSERT INTO allergen (name) VALUES ('Gluten');

INSERT INTO dietary_restriction (name) VALUES ('Vegetarian');
INSERT INTO dietary_restriction (name) VALUES ('Vegan');
INSERT INTO dietary_restriction (name) VALUES ('Non-Veg');

INSERT INTO menuitem_allergen (menuitem_id, allergen_id) VALUES (1, 1);
INSERT INTO menuitem_allergen (menuitem_id, allergen_id) VALUES (1, 2);
INSERT INTO menuitem_allergen (menuitem_id, allergen_id) VALUES (2, 2);
INSERT INTO menuitem_allergen (menuitem_id, allergen_id) VALUES (3, 1);
INSERT INTO menuitem_allergen (menuitem_id, allergen_id) VALUES (3, 2);
INSERT INTO menuitem_allergen (menuitem_id, allergen_id) VALUES (4, 1);
INSERT INTO menuitem_allergen (menuitem_id, allergen_id) VALUES (4, 2);
INSERT INTO menuitem_allergen (menuitem_id, allergen_id) VALUES (5, 1);
INSERT INTO menuitem_allergen (menuitem_id, allergen_id) VALUES (5, 2);

INSERT INTO menuitem_dietaryrestriction (menuitem_id, dietaryrestriction_id) VALUES (1, 1);
INSERT INTO menuitem_dietaryrestriction (menuitem_id, dietaryrestriction_id) VALUES (2, 2);
INSERT INTO menuitem_dietaryrestriction (menuitem_id, dietaryrestriction_id) VALUES (3, 1);
INSERT INTO menuitem_dietaryrestriction (menuitem_id, dietaryrestriction_id) VALUES (4, 3);
INSERT INTO menuitem_dietaryrestriction (menuitem_id, dietaryrestriction_id) VALUES (5, 1);
