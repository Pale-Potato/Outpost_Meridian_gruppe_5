package org.example.repository;

import org.example.database.DatabaseConnection;
import org.example.model.items.Item;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

//public class InventoryRepository {
//    public Item findByID(int id) throws SQLException {
//        String sql = """
//                SELECT * FROM items WHERE itemID = ?;
//                """;
//        try (Connection connection = DatabaseConnection.getConnection();
//             PreparedStatement statement = connection.prepareStatement(sql)) {
//            statement.setInt(1, id);
//            try (ResultSet result = statement.executeQuery()) {
//                if (result.next()) {
//                    return new Item(
//                            result.getInt("itemID"),
//                            result.getString("itemName"),
//                            result.getDouble("weight"),
//                            result.getInt("categoryID"),
//                            result.getInt("handTypeID"),
//                            result.getBoolean("stackable")
//                    );
//                }
//            }
//        }
//        return null;
//    }

//    public Item findByID(int id) throws SQLException {
//        String sql = """
//            SELECT i.itemID, i.itemName, i.weight, c.categoryName, h.handTypeName
//            FROM items i
//            JOIN item_categories c ON c.categoryID = i.categoryID
//            LEFT JOIN hand_types h ON h.handTypeID = i.handTypeID
//            WHERE i.itemID = ?;
//            """;
//
//        try (Connection connection = DatabaseConnection.getConnection();
//             PreparedStatement statement = connection.prepareStatement(sql)) {
//            statement.setInt(1, id);
//
//            try (ResultSet result = statement.executeQuery()) {
//                if (!result.next()) {
//                    return null;
//                }
//
//                int itemId = result.getInt("itemID");
//                String name = result.getString("itemName");
//                double weight = result.getDouble("weight");
//                Catagory category = parseCategory(result.getString("categoryName"));
//
//                return switch (category) {
//                    case WEAPONS -> new Weapon(
//                            itemId, name, weight, category,
//                            parseHandType(result.getString("handTypeName")));
//                    case ARMOR -> new Armor(itemId, name, weight, category);
//                    case TOOLS -> new Tool(itemId, name, weight, category);
//                    case CONSUMABLES -> new Consumable(itemId, name, weight, category);
//                    case SPECIALS -> new SpecialItem(itemId, name, weight, category);
//                };
//            }
//        }
//    }
//
//    private static Catagory parseCategory(String name) throws SQLException {
//        try {
//            return Catagory.valueOf(name);
//        } catch (IllegalArgumentException e) {
//            throw new SQLException("Unknown item category: " + name, e);
//        }
//    }
//
//    private static HandType parseHandType(String name) throws SQLException {
//        if (name == null) {
//            throw new SQLException("Weapon is missing its hand type");
//        }
//        try {
//            return HandType.valueOf(name);
//        } catch (IllegalArgumentException e) {
//            throw new SQLException("Unknown hand type: " + name, e);
//        }
//    }
//
//
//
//}
