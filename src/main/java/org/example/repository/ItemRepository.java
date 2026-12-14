package org.example.repository;
import org.example.database.DatabaseConnection;
import org.example.model.items.*;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ItemRepository {


    /**
     * Gemmer en ny genstand i databasen og markerer den som stabelbar, hvis den implementerer
     * Stackable.
     */
    public void createItem(Item item) throws SQLException{
        String sql = """
                INSERT INTO items (itemName, weight, categoryID, handtypeID, stackable) VALUES (?,?,?,?,?);
                """;
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, item.getName());
            statement.setBigDecimal(2, item.getWeight());
            statement.setInt(3, getCategoryID(item.getCategory()));
            statement.setInt(4, getHandTypeID(item.getHandType()));
            statement.setBoolean(5, item instanceof Stackable);
            statement.executeUpdate();
        }
    }

    /**
     * Opretter den underklasse af Item, der passer til kategorien, ud fra de indlæste
     * oplysninger.
     */
    public Item createItemFromData(
            Integer id,
            String name,
            BigDecimal weight,
            Category category,
            HandType handType) {

        switch (category) {

            case ARMOR:
                return new Armor(id, name, weight, handType);

            case CONSUMABLES:
                return new Consumable(id, name, weight, handType);

            case SPECIALS:
                return new SpecialItem(id, name, weight, handType);

            case TOOLS:
                return new Tool(id, name, weight, handType);

            case WEAPONS:
                return new Weapon(id, name, weight, handType);

            default:
                return new Item(id, name, weight, category, handType);
        }
    }



    /**
     * Henter en genstand fra databasen ud fra dens id. Returnerer null, hvis den ikke findes.
     */
    public Item getItemById(Integer id) throws SQLException {

        String sql = """
        SELECT *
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

                    String handTypeName = result.getString("handTypeName");

                    HandType handType = handTypeName == null
                            ? null
                            : HandType.valueOf(handTypeName);

                    return createItemFromData(
                            result.getInt("itemID"),
                            result.getString("itemName"),
                            result.getBigDecimal("weight"),
                            Category.valueOf(result.getString("categoryName")),
                            handType
                    );
                }
            }
        }

        return null;
    }

    /**
     * Henter alle genstandstyper fra databasen.
     */
    public List<Item> getAllItems() throws SQLException {

        String sql = """
            SELECT items.*, item_categories.categoryName, hand_types.handTypeName
            FROM items
            JOIN item_categories
            ON items.categoryID = item_categories.categoryID
            LEFT JOIN hand_types
            ON items.handTypeID = hand_types.handTypeID
            """;

        List<Item> items = new ArrayList<>();

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            try (ResultSet result = statement.executeQuery()) {

                while (result.next()) {

                    String handTypeName = result.getString("handTypeName");

                    HandType handType = handTypeName == null
                            ? null
                            : HandType.valueOf(handTypeName);

                    Item item = createItemFromData(
                            result.getInt("itemID"),
                            result.getString("itemName"),
                            result.getBigDecimal("weight"),
                            Category.valueOf(result.getString("categoryName")),
                            handType
                    );

                    items.add(item);
                }
            }
        }

        return items;
    }

    /**
     * Opdaterer genstandens oplysninger i databasen og returnerer, om en post blev ændret.
     */
    public boolean updateItem(Integer id, Item item) throws SQLException {

        String sql = """
            UPDATE items
            SET itemName = ?, weight = ?, categoryID = ?, handTypeID = ?, stackable = ?
            WHERE itemID = ?
            """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, item.getName());
            statement.setBigDecimal(2, item.getWeight());
            statement.setInt(3, getCategoryID(item.getCategory()));

            if (item.getHandType() == null) {
                statement.setNull(4, java.sql.Types.INTEGER);
            } else {
                statement.setInt(4, getHandTypeID(item.getHandType()));
            }

            statement.setBoolean(5, item instanceof Stackable);
            statement.setInt(6, id);

            return statement.executeUpdate() > 0;
        }
    }

    /**
     * Sletter genstanden fra databasen og returnerer, om en post blev slettet.
     */
    public boolean deleteItem(Integer id) throws SQLException {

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

    /**
     * Undersøger, om genstandens id findes i databasen.
     */
    public boolean itemExists(Integer id) throws SQLException {

        String sql = """
            SELECT *
            FROM items
            WHERE itemID = ?
            """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, id);

            try (ResultSet result = statement.executeQuery()) {

                return result.next();
            }
        }
    }

    /**
     * Henter alle genstande i den valgte kategori.
     */
    public List<Item> getItemByCategory(Category category) throws SQLException {

        String sql = """
            SELECT items.*, item_categories.categoryName, hand_types.handTypeName
            FROM items
            JOIN item_categories
            ON items.categoryID = item_categories.categoryID
            LEFT JOIN hand_types
            ON items.handTypeID = hand_types.handTypeID
            WHERE item_categories.categoryName = ?
            """;

        List<Item> items = new ArrayList<>();

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, category.name());

            try (ResultSet result = statement.executeQuery()) {

                while (result.next()) {

                    String handTypeName = result.getString("handTypeName");

                    HandType handType = handTypeName == null
                            ? null
                            : HandType.valueOf(handTypeName);

                    Item item = createItemFromData(
                            result.getInt("itemID"),
                            result.getString("itemName"),
                            result.getBigDecimal("weight"),
                            Category.valueOf(result.getString("categoryName")),
                            handType
                    );

                    items.add(item);
                }
            }
        }

        return items;
    }

    /**
     * Henter genstande, hvis navn indeholder søgeteksten, ved hjælp af SQL LIKE.
     */
    public List<Item> getItemByName(String name) throws SQLException {

        String sql = """
            SELECT items.*, item_categories.categoryName, hand_types.handTypeName
            FROM items
            JOIN item_categories
            ON items.categoryID = item_categories.categoryID
            LEFT JOIN hand_types
            ON items.handTypeID = hand_types.handTypeID
            WHERE items.itemName LIKE ?
            """;

        List<Item> items = new ArrayList<>();

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, "%" + name + "%");

            try (ResultSet result = statement.executeQuery()) {

                while (result.next()) {

                    String handTypeName = result.getString("handTypeName");

                    HandType handType = handTypeName == null
                            ? null
                            : HandType.valueOf(handTypeName);

                    Item item = createItemFromData(
                            result.getInt("itemID"),
                            result.getString("itemName"),
                            result.getBigDecimal("weight"),
                            Category.valueOf(result.getString("categoryName")),
                            handType
                    );

                    items.add(item);
                }
            }
        }

        return items;
    }

    /**
     * Henter alle registrerede kategorier fra databasen.
     */
    public List<Category> getAllCategories() throws SQLException {

        String sql = """
            SELECT categoryName
            FROM item_categories
            """;

        List<Category> categories = new ArrayList<>();

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            try (ResultSet result = statement.executeQuery()) {

                while (result.next()) {

                    Category category = Category.valueOf(
                            result.getString("categoryName")
                    );

                    categories.add(category);
                }
            }
        }

        return categories;
    }


    /**
     * Henter alle registrerede håndtyper fra databasen.
     */
    public List<HandType> getAllHandTypes() throws SQLException {

        String sql = """
            SELECT handTypeName
            FROM hand_types
            """;

        List<HandType> handTypes = new ArrayList<>();

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            try (ResultSet result = statement.executeQuery()) {

                while (result.next()) {

                    HandType handType = HandType.valueOf(
                            result.getString("handTypeName")
                    );

                    handTypes.add(handType);
                }
            }
        }

        return handTypes;
    }

    /**
     * Finder kategoriens database-id. Kaster SQLException, hvis kategorien ikke findes.
     */
    public int getCategoryID(Category category) throws SQLException {

        String sql = "SELECT categoryID FROM item_categories WHERE categoryName = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, category.name());

            try (ResultSet resultSet = statement.executeQuery()) {

                if (resultSet.next()) {
                    return resultSet.getInt("categoryID");
                }

                throw new SQLException("Category not found: " + category);
            }
        }
    }

    /**
     * Finder håndtypens database-id. Kaster SQLException, hvis håndtypen ikke findes.
     */
    public int getHandTypeID(HandType handType) throws SQLException {

        String sql = "SELECT handTypeID FROM hand_types WHERE handTypeName = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, handType.name());

            try (ResultSet resultSet = statement.executeQuery()) {

                if (resultSet.next()) {
                    return resultSet.getInt("handTypeID");
                }

                throw new SQLException("Handtype not found: " + handType);
            }
        }
    }

    /**
     * Læser databasens angivelse af, om genstanden kan stables. Returnerer false, hvis den
     * ikke findes.
     */
    public boolean isItemStackable(Integer itemID) throws SQLException {
        String sql = "SELECT stackable FROM items WHERE itemID = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, itemID);

            try (ResultSet result = statement.executeQuery()) {
                if (result.next()) {
                    return result.getBoolean("stackable");
                }
                return false;
            }
        }
    }



}



