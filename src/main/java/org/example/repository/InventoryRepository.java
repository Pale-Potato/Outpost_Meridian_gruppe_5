package org.example.repository;

import org.example.database.DatabaseConnection;
import org.example.model.Inventory;
import org.example.model.items.*;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class InventoryRepository {

    /**
     * Henter inventaret med indhold og kapacitetsgrænser. Returnerer null, hvis id ikke
     * findes.
     */
    public Inventory getInventoryById(Integer inventoryID) throws SQLException {
        String sql = "SELECT * FROM inventory WHERE inventoryID = ?";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, inventoryID);
            try (ResultSet result = statement.executeQuery()) {
                if (!result.next()) {
                    return null;
                }
                return new Inventory(getInventoryItems(inventoryID),
                        result.getInt("maxSlots"), result.getBigDecimal("maxWeight"),
                        result.getInt("unlockedSlots"));
            }
        }
    }

    /**
     * Finder karakterens inventar-id eller returnerer null, hvis karakteren ikke har et
     * inventar.
     */
    public Integer getInventoryIdByCharacter(Integer characterID) throws SQLException {

        String sql = "SELECT inventoryID FROM inventory WHERE characterID = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, characterID);

            try (ResultSet result = statement.executeQuery()) {

                if (result.next()) {
                    return result.getInt("inventoryID");
                }
            }
        }

        return null;
    }

    /**
     * Låser det ønskede antal ekstra pladser op, hvis antallet er positivt og maksimum ikke
     * overskrides.
     */
    public boolean unlockSlots(Integer inventoryID, int additionalSlots) throws SQLException {
        if (additionalSlots <= 0) {
            return false;
        }
        String sql = """
                UPDATE inventory
                SET unlockedSlots = unlockedSlots + ?
                WHERE inventoryID = ? AND ? <= maxSlots - unlockedSlots
                """;
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, additionalSlots);
            statement.setInt(2, inventoryID);
            statement.setInt(3, additionalSlots);
            return statement.executeUpdate() > 0;
        }
    }

    /**
     * Gemmer et nyt inventar til karakteren med de angivne grænser for vægt og pladser.
     */
    public void createInventory(Integer characterID, Inventory inventory) throws SQLException {

        String sql = """
                INSERT INTO inventory (characterID, maxSlots, unlockedSlots, maxWeight)
                VALUES (?, ?, ?, ?)
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, characterID);
            statement.setInt(2, inventory.getMaxSlots());
            statement.setInt(3, inventory.getUnlockedSlots());
            statement.setBigDecimal(4, inventory.getMaxWeight());

            statement.executeUpdate();
        }
    }


    /**
     * Henter karakterens inventar med indhold. Returnerer null, hvis det ikke findes.
     */
    public Inventory getInventoryByCharacter(Integer characterID) throws SQLException {

        String sql = """
                SELECT *
                FROM inventory
                WHERE characterID = ?
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, characterID);

            try (ResultSet result = statement.executeQuery()) {

                if (result.next()) {

                    int inventoryID = result.getInt("inventoryID");

                    List<Item> items = getInventoryItems(inventoryID);

                    return new Inventory(
                            items,
                            result.getInt("maxSlots"),
                            result.getBigDecimal("maxWeight"),
                            result.getInt("unlockedSlots")
                    );
                }
            }
        }

        return null;
    }


    /**
     * Henter inventarets genstande med ét listeelement pr. eksemplar.
     */
    public List<Item> getInventoryItems(Integer inventoryID) throws SQLException {

        String sql = """
                SELECT items.*, inventory_items.quantity, item_categories.categoryName, hand_types.handTypeName
                FROM inventory_items
                JOIN items
                ON inventory_items.itemID = items.itemID
                JOIN item_categories
                ON items.categoryID = item_categories.categoryID
                LEFT JOIN hand_types
                ON items.handTypeID = hand_types.handTypeID
                WHERE inventory_items.inventoryID = ?
                """;

        List<Item> items = new ArrayList<>();

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, inventoryID);

            try (ResultSet result = statement.executeQuery()) {

                while (result.next()) {

                    String handTypeName = result.getString("handTypeName");

                    HandType handType = handTypeName == null
                            ? null
                            : HandType.valueOf(handTypeName);

                    Item item = new Item(
                            result.getInt("itemID"),
                            result.getString("itemName"),
                            result.getBigDecimal("weight"),
                            Category.valueOf(result.getString("categoryName")),
                            handType
                    );

                    // Listen er et øjebliksbillede med ét element pr. eksemplar.
                    for (int i = 0; i < result.getInt("quantity"); i++) {
                        items.add(item);
                    }
                }
            }
        }

        return items;
    }


    /**
     * Øger antallet af genstanden i databasen eller opretter en post, hvis den ikke allerede
     * ligger i inventaret.
     */
    public void addItem(Integer inventoryID, Integer itemID, int quantity) throws SQLException {

        String sql = """
                UPDATE inventory_items
                SET quantity = quantity + ?
                WHERE inventoryID = ? AND itemID = ?
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, quantity);
            statement.setInt(2, inventoryID);
            statement.setInt(3, itemID);

            int rowsUpdated = statement.executeUpdate();

            if (rowsUpdated == 0) {

                String insertSql = """
                        INSERT INTO inventory_items (inventoryID, itemID, quantity)
                        VALUES (?, ?, ?)
                        """;

                try (PreparedStatement insertStatement = connection.prepareStatement(insertSql)) {

                    insertStatement.setInt(1, inventoryID);
                    insertStatement.setInt(2, itemID);
                    insertStatement.setInt(3, quantity);

                    insertStatement.executeUpdate();
                }
            }
        }
    }


    /**
     * Reducerer antallet eller sletter posten, hvis hele beholdningen fjernes. Returnerer om
     * en post blev ændret.
     */
    public boolean removeItem(Integer inventoryID, Integer itemID, int quantity) throws SQLException {

        int currentQuantity = getItemQuantity(inventoryID, itemID);

        if (currentQuantity == 0) {
            return false;
        }

        if (quantity >= currentQuantity) {

            String sql = """
                    DELETE FROM inventory_items
                    WHERE inventoryID = ? AND itemID = ?
                    """;

            try (Connection connection = DatabaseConnection.getConnection();
                 PreparedStatement statement = connection.prepareStatement(sql)) {

                statement.setInt(1, inventoryID);
                statement.setInt(2, itemID);

                return statement.executeUpdate() > 0;
            }
        } else {

            String sql = """
                    UPDATE inventory_items
                    SET quantity = quantity - ?
                    WHERE inventoryID = ? AND itemID = ?
                    """;

            try (Connection connection = DatabaseConnection.getConnection();
                 PreparedStatement statement = connection.prepareStatement(sql)) {

                statement.setInt(1, quantity);
                statement.setInt(2, inventoryID);
                statement.setInt(3, itemID);

                return statement.executeUpdate() > 0;
            }
        }
    }


    /**
     * Sætter antallet på en eksisterende inventarpost og returnerer, om en post blev ændret.
     */
    public boolean updateItemQuantity(Integer inventoryID, Integer itemID, int quantity) throws SQLException {

        String sql = """
                UPDATE inventory_items
                SET quantity = ?
                WHERE inventoryID = ? AND itemID = ?
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, quantity);
            statement.setInt(2, inventoryID);
            statement.setInt(3, itemID);

            return statement.executeUpdate() > 0;
        }
    }


    /**
     * Henter antallet af en bestemt genstand i inventaret. Returnerer nul, hvis den ikke
     * findes.
     */
    public int getItemQuantity(Integer inventoryID, Integer itemID) throws SQLException {

        String sql = """
                SELECT quantity
                FROM inventory_items
                WHERE inventoryID = ? AND itemID = ?
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, inventoryID);
            statement.setInt(2, itemID);

            try (ResultSet result = statement.executeQuery()) {

                if (result.next()) {
                    return result.getInt("quantity");
                }
            }
        }

        return 0;
    }

    /**
     * Undersøger, om genstanden har en post i inventaret.
     */
    public boolean itemIsInInventory(Integer inventoryID, Integer itemID) throws SQLException {

        String sql = """
                SELECT *
                FROM inventory_items
                WHERE inventoryID = ? AND itemID = ?
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, inventoryID);
            statement.setInt(2, itemID);

            try (ResultSet result = statement.executeQuery()) {

                return result.next();
            }
        }
    }

    /**
     * Returnerer den samlede vægt af alle eksemplarer i inventaret.
     */
    public BigDecimal getCurrentWeight(Integer inventoryID) throws SQLException {

        String sql = """
                SELECT COALESCE(SUM(items.weight * inventory_items.quantity), 0.00) AS totalWeight
                FROM inventory_items
                JOIN items
                ON inventory_items.itemID = items.itemID
                WHERE inventory_items.inventoryID = ?
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, inventoryID);

            try (ResultSet result = statement.executeQuery()) {

                if (result.next()) {
                    return result.getBigDecimal("totalWeight");
                }
            }
        }

        return BigDecimal.ZERO;
    }


    /**
     * Tæller pladser i databasen med én plads pr. stabelbar type og én pr. eksemplar af
     * øvrige genstande.
     */
    public int getUsedSlots(Integer inventoryID) throws SQLException {

        String sql = """
                SELECT COALESCE(SUM(CASE WHEN items.stackable THEN 1
                                        ELSE inventory_items.quantity END), 0)
                FROM inventory_items
                JOIN items ON inventory_items.itemID = items.itemID
                WHERE inventory_items.inventoryID = ?
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, inventoryID);

            try (ResultSet result = statement.executeQuery()) {

                if (result.next()) {
                    return result.getInt(1);
                }
            }
        }

        return 0;
    }


    /**
     * Henter antallet af oplåste pladser fra databasen. Returnerer nul, hvis inventaret ikke
     * findes.
     */
    public int getUnlockedSlots(Integer inventoryID) throws SQLException {

        String sql = """
                SELECT unlockedSlots
                FROM inventory
                WHERE inventoryID = ?
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, inventoryID);

            try (ResultSet result = statement.executeQuery()) {

                if (result.next()) {
                    return result.getInt("unlockedSlots");
                }
            }
        }

        return 0;
    }
    /**
     * Undersøger, om inventarets id findes i databasen.
     */
    public boolean inventoryExists(Integer inventoryID) throws SQLException {
        String sql = "SELECT 1 FROM inventory WHERE inventoryID = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, inventoryID);

            try (ResultSet result = statement.executeQuery()) {
                return result.next();
            }
        }
    }
}