CREATE DATABASE IF NOT EXISTS OutpostMeridian
CHARACTER SET utf8mb4;

USE OutpostMeridian;

-- CHARACTER
CREATE TABLE IF NOT EXISTS characters (
                                          characterID INT AUTO_INCREMENT PRIMARY KEY,
                                          characterName VARCHAR(120) NOT NULL
    );


-- INVENTORY
CREATE TABLE IF NOT EXISTS inventory (
                                         inventoryID INT AUTO_INCREMENT PRIMARY KEY,
                                         characterID INT NOT NULL UNIQUE,
                                         maxSlots INT NOT NULL DEFAULT 160,
                                         unlockedSlots INT NOT NULL DEFAULT 40,
                                         maxWeight DECIMAL(5,2) NOT NULL DEFAULT 60.00,

    FOREIGN KEY (characterID)
    REFERENCES characters(characterID)
    );


-- ITEM CATEGORIES
CREATE TABLE IF NOT EXISTS item_categories (
                                               categoryID INT AUTO_INCREMENT PRIMARY KEY,
                                               categoryName VARCHAR(50) NOT NULL UNIQUE
    );


-- HAND TYPES
CREATE TABLE IF NOT EXISTS hand_types (
                                          handTypeID INT AUTO_INCREMENT PRIMARY KEY,
                                          handTypeName VARCHAR(50) NOT NULL UNIQUE
    );


-- ITEMS
CREATE TABLE IF NOT EXISTS items (
                                     itemID INT AUTO_INCREMENT PRIMARY KEY,
                                     itemName VARCHAR(120) NOT NULL,
    weight DECIMAL(5,2) NOT NULL,
    categoryID INT NOT NULL,
    handTypeID INT NULL,
    stackable BOOLEAN NOT NULL DEFAULT FALSE,

    FOREIGN KEY (categoryID)
    REFERENCES item_categories(categoryID),

    FOREIGN KEY (handTypeID)
    REFERENCES hand_types(handTypeID),

    CHECK (weight >= 0)
    );


-- INVENTORY ITEMS
CREATE TABLE IF NOT EXISTS inventory_items (
                                               inventoryID INT NOT NULL,
                                               itemID INT NOT NULL,
                                               quantity INT NOT NULL DEFAULT 1,

                                               PRIMARY KEY (inventoryID, itemID),

    FOREIGN KEY (inventoryID)
    REFERENCES inventory(inventoryID),

    FOREIGN KEY (itemID)
    REFERENCES items(itemID),

    CHECK (quantity > 0)
    );


-- INSERT CATEGORIES
INSERT INTO item_categories (categoryName)
VALUES
    ('WEAPONS'),
    ('ARMOR'),
    ('TOOLS'),
    ('CONSUMABLES'),
    ('SPECIALS');


-- INSERT HAND TYPES
INSERT INTO hand_types (handTypeName)
VALUES
    ('PRIMARY'),
    ('OFF_HAND'),
    ('TWO_HANDED');

-- CHARACTER EQUIPMENT
CREATE TABLE IF NOT EXISTS character_equipment (
                                                   characterID INT NOT NULL,
                                                   handSlot VARCHAR(20) NOT NULL,
                                                   itemID INT NOT NULL,

                                                   PRIMARY KEY (characterID, handSlot),

                                                   FOREIGN KEY (characterID)
                                                       REFERENCES characters(characterID),

                                                   FOREIGN KEY (itemID)
                                                       REFERENCES items(itemID),

                                                   CHECK (handSlot IN ('PRIMARY', 'OFF_HAND'))
);