package org.example.repository;

import org.example.database.DatabaseConnection;
import org.example.model.items.Item;
import org.example.model.items.HandType;
import org.example.model.items.Category;

import java.sql.*;
import java.util.EnumMap;
import java.util.Map;

public class EquipmentRepository {

    private final ItemRepository itemRepository;

    public EquipmentRepository() {
        this.itemRepository = new ItemRepository();
    }

    //Gemmer et item i karakterens udstyr.
    public void equipItem(Integer characterID, HandType handSlot, Integer itemID)
            throws SQLException {

        String sql = """
                INSERT INTO character_equipment (characterID, handSlot, itemID)
                VALUES (?, ?, ?)
                ON DUPLICATE KEY UPDATE itemID = VALUES(itemID)
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, characterID);
            statement.setString(2, handSlot.name());
            statement.setInt(3, itemID);

            statement.executeUpdate();
        }
    }


    //Henter karakterens udstyr fra databasen.
    public Map<HandType, Item> getEquippedItems(Integer characterID)
            throws SQLException {

        String sql = """
                SELECT
                    character_equipment.handSlot,
                    items.itemID,
                    items.itemName,
                    items.weight,
                    item_categories.categoryName,
                    hand_types.handTypeName

                FROM character_equipment

                JOIN items
                    ON character_equipment.itemID = items.itemID

                JOIN item_categories
                    ON items.categoryID = item_categories.categoryID

                LEFT JOIN hand_types
                    ON items.handTypeID = hand_types.handTypeID

                WHERE character_equipment.characterID = ?
                """;

        Map<HandType, Item> equipment = new EnumMap<>(HandType.class);

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, characterID);

            try (ResultSet result = statement.executeQuery()) {

                while (result.next()) {

                    HandType handSlot = HandType.valueOf(
                            result.getString("handSlot")
                    );

                    String handTypeName = result.getString("handTypeName");

                    HandType itemHandType = handTypeName == null
                            ? null
                            : HandType.valueOf(handTypeName);

                    Item item = itemRepository.createItemFromData(
                            result.getInt("itemID"),
                            result.getString("itemName"),
                            result.getBigDecimal("weight"),
                            Category.valueOf(result.getString("categoryName")),
                            itemHandType
                    );

                    equipment.put(handSlot, item);
                }
            }
        }

        return equipment;
    }


    //Fjerner en bestemt genstand fra karakterens udstyr.
    public boolean removeItemFromEquipment(Integer characterID, Integer itemID)
            throws SQLException {

        String sql = """
                DELETE FROM character_equipment
                WHERE characterID = ? AND itemID = ?
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, characterID);
            statement.setInt(2, itemID);

            return statement.executeUpdate() > 0;
        }
    }


    //Fjerner alt udstyr fra en bestemt hånd.
    public boolean unequipItem(Integer characterID, HandType handSlot)
            throws SQLException {

        String sql = """
                DELETE FROM character_equipment
                WHERE characterID = ? AND handSlot = ?
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, characterID);
            statement.setString(2, handSlot.name());

            return statement.executeUpdate() > 0;
        }
    }
}