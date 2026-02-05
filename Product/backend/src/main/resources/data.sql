INSERT INTO MenuCategory (Name, DisplayOrder) VALUES ('PIZZA', 0);
INSERT INTO MenuCategory (Name, DisplayOrder) VALUES ('SIDES', 1);
INSERT INTO MenuCategory (Name, DisplayOrder) VALUES ('DRINKS', 2);
INSERT INTO MenuItem (Name, Description, Price, Calories, CategoryID, stock) VALUES ('Loaded Fries', 'Crispy golden fries lightly salted and served hot', 7, 250, 1, 5);
INSERT INTO MenuItem (Name, Description, Price, Calories, CategoryID, stock) VALUES ('Sweet Potato Fries', 'Crispy on the outside soft on the inside with a subtle natural sweetness', 7, 350, 1, 5);
INSERT INTO MenuItem (Name, Description, Price, Calories, CategoryID, stock) values ('Margherita', 'Classic tomato sauce mozzerella and fresh basil', 12, 550, 0, 5);
INSERT INTO MenuItem (Name, Description, Price, Calories, CategoryID, stock) values ('Pepperoni', 'Tomato sauce mozzerella and spicy pepperoni', 12, 550, 0, 5);
INSERT INTO MenuItem (Name, Description, Price, Calories, CategoryID, stock) values ('BBQ Chicken', 'BBQ sauce topped with grilled chicken and mozzerella', 12, 550, 0, 5);
INSERT INTO MenuItem (Name, Description, Price, Calories, CategoryID, stock) values ('Lemonade', 'Freshly squeezed lemons to make the classic drink', 3, 10, 2, 5);
INSERT INTO MenuItem (Name, Description, Price, Calories, CategoryID, stock) values ('Sparkling water', 'Carbonated water', 3, 2, 2, 5);
INSERT INTO Allergens (Name) VALUES ('Dairy');
INSERT INTO Allergens (Name) VALUES ('Gluten');
INSERT INTO DietaryRestriction (Name) VALUES ('Vegetarian')
INSERT INTO DietaryRestriction (Name) VALUES ('Vegan')
INSERT INTO DietaryRestriction (Name) VALUES ('Non-Veg')
INSERT INTO MenuItemAllergens (MenuItemID, AllergenID) VALUES (0, 1);
INSERT INTO MenuItemAllergens (MenuItemID, AllergenID) VALUES (0, 2);
INSERT INTO MenuItemAllergens (MenuItemID, AllergenID) VALUES (1, 1);
INSERT INTO MenuItemAllergens (MenuItemID, AllergenID) VALUES (2, 1);
INSERT INTO MenuItemAllergens (MenuItemID, AllergenID) VALUES (2, 2);
INSERT INTO MenuItemAllergens (MenuItemID, AllergenID) VALUES (3, 1);
INSERT INTO MenuItemAllergens (MenuItemID, AllergenID) VALUES (3, 2);
INSERT INTO MenuItemAllergens (MenuItemID, AllergenID) VALUES (4, 1);
INSERT INTO MenuItemAllergens (MenuItemID, AllergenID) VALUES (4, 2);
INSERT INTO MenuItemAllergens (MenuItemID, AllergenID) VALUES (5, 1);
INSERT INTO MenuItemAllergens (MenuItemID, AllergenID) VALUES (5, 2);
INSERT INTO MenuItemDietaryRestriction (MenuItemID, DietaryRestrictionID) VALUES (0, 0)
INSERT INTO MenuItemDietaryRestriction (MenuItemID, DietaryRestrictionID) VALUES (1, 1)
INSERT INTO MenuItemDietaryRestriction (MenuItemID, DietaryRestrictionID) VALUES (2, 0)
INSERT INTO MenuItemDietaryRestriction (MenuItemID, DietaryRestrictionID) VALUES (3, 2)
INSERT INTO MenuItemDietaryRestriction (MenuItemID, DietaryRestrictionID) VALUES (4, 2)
INSERT INTO MenuItemDietaryRestriction (MenuItemID, DietaryRestrictionID) VALUES (5, 0)