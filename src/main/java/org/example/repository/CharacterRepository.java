package org.example.repository;

import org.example.database.DatabaseConnection;
import org.example.model.Character;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class CharacterRepository {

    /**
     * Henter alle karakterer fra databasen uden at indlæse deres inventarer.
     */
    public List<Character> getAllCharacters() throws SQLException {

        String sql = "SELECT * FROM characters";

        List<Character> characters = new ArrayList<>();

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {

            while (result.next()) {

                int characterID = result.getInt("characterID");
                String characterName = result.getString("characterName");

                Character character = new Character(
                        characterID,
                        characterName,
                        null
                );

                characters.add(character);
            }
        }

        return characters;
    }
}