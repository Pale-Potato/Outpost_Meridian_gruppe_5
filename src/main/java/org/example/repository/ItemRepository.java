package org.example.repository;
import org.example.database.DatabaseConnection;
import org.example.model.items.*;

import java.sql.*;

    public class ItemRepository {

        // CREATE
        public int addItem(Item item) throws SQLException {

            String sql = """
                INSERT INTO items
                (itemName, weight, categoryID, handTypeID, stackable)
                VALUES (?, ?, ?, ?, ?)
                """;

            try (Connection connection = DatabaseConnection.getConnection();
                 PreparedStatement statement = connection.prepareStatement(
                         sql, Statement.RETURN_GENERATED_KEYS)) {

                statement.setString(1, item.getName());
                statement.setDouble(2, item.getWeight());

                statement.setInt(3, getCategoryID(connection, item.getCatagory()));

                if (item instanceof Weapon weapon) {
                    statement.setInt(4, getHandTypeID(connection, weapon.getHandtype()));
                } else {
                    statement.setNull(4, Types.INTEGER);
                }

                statement.setBoolean(5, item instanceof Stackable);

                statement.executeUpdate();

                try (ResultSet keys = statement.getGeneratedKeys()) {
                    if (keys.next()) {
                        return keys.getInt(1);
                    }
                }
            }

            return -1;
        }


        // READ
        public Item findByID(int id) throws SQLException {

            String sql = """
                SELECT items.*, item_categories.categoryName,
                       hand_types.handTypeName
                FROM items
                JOIN item_categories
                ON items.categoryID = item_categories.categoryID
                LEFT JOIN hand_types
                ON items.handTypeID = hand_types.handTypeID
                WHERE items.itemID = ?
                """;

            try (Connection connection = DatabaseConnection.getConnection();
                 PreparedStatement statement = connection.prepareStatement(sql)) {

                statement.setInt(1, id);

                try (ResultSet result = statement.executeQuery()) {

                    if (result.next()) {

                        int itemID = result.getInt("itemID");
                        String name = result.getString("itemName");
                        double weight = result.getDouble("weight");

                        Category category = Category.valueOf(
                                result.getString("categoryName")
                        );

                        return switch (category) {

                            case WEAPONS -> {
                                HandType handType = HandType.valueOf(
                                        result.getString("handTypeName")
                                );

                                yield new Weapon(itemID, name, weight,
                                        category, handType);
                            }

                            case ARMOR ->
                                    new Armor(itemID, name, weight, category);

                            case TOOLS ->
                                    new Tool(itemID, name, weight, category);

                            case CONSUMABLES ->
                                    new Consumable(itemID, name, weight, category);

                            case SPECIALS ->
                                    new SpecialItem(itemID, name, weight, category);
                        };
                    }
                }
            }

            return null;
        }


        // UPDATE
        public boolean updateItem(Item item) throws SQLException {

            String sql = """
                UPDATE items
                SET itemName = ?,
                    weight = ?,
                    categoryID = ?,
                    handTypeID = ?,
                    stackable = ?
                WHERE itemID = ?
                """;

            try (Connection connection = DatabaseConnection.getConnection();
                 PreparedStatement statement = connection.prepareStatement(sql)) {

                statement.setString(1, item.getName());
                statement.setDouble(2, item.getWeight());

                statement.setInt(3, getCategoryID(connection, item.getCatagory()));

                if (item instanceof Weapon weapon) {
                    statement.setInt(4, getHandTypeID(connection, weapon.getHandtype()));
                } else {
                    statement.setNull(4, Types.INTEGER);
                }

                statement.setBoolean(5, item instanceof Stackable);
                statement.setInt(6, item.getId());

                return statement.executeUpdate() > 0;
            }
        }


        // DELETE
        public boolean deleteItem(int id) throws SQLException {

            String sql = """
                DELETE FROM items
                WHERE itemID = ?
                """;

            try (Connection connection = DatabaseConnection.getConnection();
                 PreparedStatement statement = connection.prepareStatement(sql)) {

                statement.setInt(1, id);

                return statement.executeUpdate() > 0;
            }
        }


        // HELPER METHODS

        private int getCategoryID(Connection connection, Category category)
                throws SQLException {

            String sql = """
                SELECT categoryID
                FROM item_categories
                WHERE categoryName = ?
                """;

            try (PreparedStatement statement = connection.prepareStatement(sql)) {

                statement.setString(1, category.name());

                try (ResultSet result = statement.executeQuery()) {

                    if (result.next()) {
                        return result.getInt("categoryID");
                    }
                }
            }

            throw new SQLException("Category not found: " + category);
        }


        private int getHandTypeID(Connection connection, HandType handType)
                throws SQLException {

            String sql = """
                SELECT handTypeID
                FROM hand_types
                WHERE handTypeName = ?
                """;

            try (PreparedStatement statement = connection.prepareStatement(sql)) {

                statement.setString(1, handType.name());

                try (ResultSet result = statement.executeQuery()) {

                    if (result.next()) {
                        return result.getInt("handTypeID");
                    }
                }
            }

            throw new SQLException("HandType not found: " + handType);
        }
    }



