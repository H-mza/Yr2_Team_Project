-- Drop in dependency order
DROP TABLE IF EXISTS MenuItemDietaryRestriction;
DROP TABLE IF EXISTS MenuItemAllergens;
DROP TABLE IF EXISTS MenuItem;
DROP TABLE IF EXISTS DietaryRestriction;
DROP TABLE IF EXISTS Allergens;
DROP TABLE IF EXISTS MenuCategory;

-- =========================================
-- MenuCategory
-- =========================================
CREATE TABLE MenuCategory (
    CategoryID   INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    Name         VARCHAR(100) NOT NULL UNIQUE,
    DisplayOrder INT NOT NULL
);

-- =========================================
-- MenuItem
-- =========================================
CREATE TABLE MenuItem (
    MenuItemID   INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    Name         VARCHAR(150) NOT NULL,
    Description  TEXT,
    Price        NUMERIC(10,2) NOT NULL CHECK (Price >= 0),
    Calories     INT CHECK (Calories IS NULL OR Calories >= 0),
    CategoryID   INT NOT NULL,
    Stock        INT NOT NULL DEFAULT 0 CHECK (Stock >= 0),

    CONSTRAINT fk_menuitem_category
        FOREIGN KEY (CategoryID)
        REFERENCES MenuCategory(CategoryID)
        ON UPDATE CASCADE
        ON DELETE RESTRICT,

    -- Prevents duplicate item names within the same category
    CONSTRAINT uq_menuitem_name_category UNIQUE (CategoryID, Name)
);

CREATE INDEX idx_menuitem_category ON MenuItem(CategoryID);

-- =========================================
-- Allergens
-- =========================================
CREATE TABLE Allergens (
    AllergenID INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    Name       VARCHAR(100) NOT NULL UNIQUE
);

-- =========================================
-- DietaryRestriction
-- =========================================
CREATE TABLE DietaryRestriction (
    DietaryRestrictionID INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    Name                 VARCHAR(100) NOT NULL UNIQUE
);

-- =========================================
-- Junction: MenuItemAllergens (M:N)
-- PK = (MenuItemID, AllergenID)
-- =========================================
CREATE TABLE MenuItemAllergens (
    MenuItemID INT NOT NULL,
    AllergenID INT NOT NULL,

    PRIMARY KEY (MenuItemID, AllergenID),

    CONSTRAINT fk_mia_menuitem
        FOREIGN KEY (MenuItemID)
        REFERENCES MenuItem(MenuItemID)
        ON UPDATE CASCADE
        ON DELETE CASCADE,

    CONSTRAINT fk_mia_allergen
        FOREIGN KEY (AllergenID)
        REFERENCES Allergens(AllergenID)
        ON UPDATE CASCADE
        ON DELETE RESTRICT
);

CREATE INDEX idx_mia_allergen ON MenuItemAllergens(AllergenID);

-- =========================================
-- Junction: MenuItemDietaryRestriction (M:N)
-- PK = (MenuItemID, DietaryRestrictionID)
-- =========================================
CREATE TABLE MenuItemDietaryRestriction (
    MenuItemID           INT NOT NULL,
    DietaryRestrictionID INT NOT NULL,

    PRIMARY KEY (MenuItemID, DietaryRestrictionID),

    CONSTRAINT fk_midr_menuitem
        FOREIGN KEY (MenuItemID)
        REFERENCES MenuItem(MenuItemID)
        ON UPDATE CASCADE
        ON DELETE CASCADE,

    CONSTRAINT fk_midr_diet
        FOREIGN KEY (DietaryRestrictionID)
        REFERENCES DietaryRestriction(DietaryRestrictionID)
        ON UPDATE CASCADE
        ON DELETE RESTRICT
);

CREATE INDEX idx_midr_diet ON MenuItemDietaryRestriction(DietaryRestrictionID);
