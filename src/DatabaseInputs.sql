USE OutpostMeridian;

-- =============================================
-- CHARACTERS (4 karakterer)
-- =============================================

INSERT INTO characters (characterName)
VALUES
    ('Commander Shepard'),
    ('Nova Knight'),
    ('Rex Storm'),
    ('Luna Vex');


-- =============================================
-- INVENTORY (4 inventories)
-- =============================================

INSERT INTO inventory (characterID, maxSlots, unlockedSlots, maxWeight)
VALUES
    (1, 160, 40, 60.00),
    (2, 160, 60, 60.00),
    (3, 160, 80, 60.00),
    (4, 160, 50, 60.00);


-- =============================================
-- ITEMS (20 items)
-- =============================================

INSERT INTO items (itemName, weight, categoryID, handTypeID, stackable)
VALUES

-- WEAPONS (categoryID = 1)
('Plasma Rifle', 8.50, 1, 3, FALSE),
('Laser Pistol', 2.50, 1, 1, FALSE),
('Combat Knife', 1.20, 1, 2, FALSE),
('Heavy Railgun', 12.00, 1, 3, FALSE),

-- ARMOR (categoryID = 2)
('Titanium Helmet', 3.00, 2, NULL, FALSE),
('Kevlar Suit', 8.00, 2, NULL, FALSE),
('Reinforced Boots', 2.50, 2, NULL, FALSE),
('Energy Shield', 5.00, 2, NULL, FALSE),

-- TOOLS (categoryID = 3)
('Mining Drill', 6.00, 3, NULL, FALSE),
('Repair Toolkit', 4.50, 3, NULL, FALSE),
('Scanner Device', 1.50, 3, NULL, FALSE),
('Multi-purpose Wrench', 2.00, 3, NULL, FALSE),

-- CONSUMABLES (categoryID = 4)
('Energy Cell', 0.50, 4, NULL, TRUE),
('Medical Kit', 1.00, 4, NULL, TRUE),
('Oxygen Canister', 2.00, 4, NULL, TRUE),
('Protein Ration', 0.30, 4, NULL, TRUE),
('Stamina Injector', 0.20, 4, NULL, TRUE),

-- SPECIALS (categoryID = 5)
('Ancient Alien Artifact', 3.50, 5, NULL, FALSE),
('Quantum Core', 2.00, 5, NULL, FALSE),
('Encrypted Data Chip', 0.10, 5, NULL, FALSE);


-- =============================================
-- INVENTORY_ITEMS (fordeling af items)
-- =============================================

INSERT INTO inventory_items (inventoryID, itemID, quantity)
VALUES

-- Commander Shepard
(1, 1, 1),
(1, 2, 1),
(1, 5, 1),
(1, 13, 10),
(1, 14, 3),
(1, 18, 1),

-- Nova Knight
(2, 3, 1),
(2, 6, 1),
(2, 9, 1),
(2, 13, 15),
(2, 15, 2),

-- Rex Storm
(3, 4, 1),
(3, 7, 1),
(3, 10, 1),
(3, 11, 1),
(3, 14, 5),
(3, 16, 20),
(3, 19, 1),

-- Luna Vex
(4, 2, 1),
(4, 5, 1),
(4, 8, 1),
(4, 12, 1),
(4, 13, 20),
(4, 17, 5),
(4, 20, 3);