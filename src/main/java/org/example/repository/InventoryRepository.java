package org.example.repository;

import org.example.database.DatabaseConnection;
import org.example.model.Inventory;
import org.example.model.items.*;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class InventoryRepository {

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
            statement.setDouble(4, inventory.getMaxWeight());

            statement.executeUpdate();
        }
    }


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
                            result.getDouble("maxWeight"),
                            result.getInt("unlockedSlots")
                    );
                }
            }
        }

        return null;
    }


    public List<Item> getInventoryItems(Integer inventoryID) throws SQLException {

        String sql = """
                SELECT items.*, item_categories.categoryName, hand_types.handTypeName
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
                            result.getDouble("weight"),
                            Category.valueOf(result.getString("categoryName")),
                            handType,
                            result.getBoolean("stackable")
                    );

                    items.add(item);
                }
            }
        }

        return items;
    }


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
        }

        else {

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


    public double getCurrentWeight(Integer inventoryID) throws SQLException {

        String sql = """
                SELECT SUM(items.weight * inventory_items.quantity) AS totalWeight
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
                    return result.getDouble("totalWeight");
                }
            }
        }

        return 0.0;
    }


    public int getUsedSlots(Integer inventoryID) throws SQLException {

        String sql = """
                SELECT COUNT(*)
                FROM inventory_items
                WHERE inventoryID = ?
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

}