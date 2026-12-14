package org.example.service;

import org.example.model.Character;
import org.example.repository.CharacterRepository;
import org.example.repository.InventoryRepository;

import java.sql.SQLException;
import java.util.List;

// Henter karakterer og kontrollerer, om en karakter har et inventory at åbne.
public class CharacterService {
    private final CharacterRepository characterRepository;
    private final InventoryRepository inventoryRepository;

    /**
     * Forbinder karaktervalget med opslag i karakterer og inventarer.
     */
    public CharacterService(CharacterRepository characterRepository,
                            InventoryRepository inventoryRepository) {
        this.characterRepository = characterRepository;
        this.inventoryRepository = inventoryRepository;
    }


     /**
      * Henter de karakterer, som spilleren kan vælge i hovedmenuen.
      */
     public List<Character> getAllCharacters() throws SQLException {
     return characterRepository.getAllCharacters();
     }


    /**
     * Finder inventarets id for den valgte karakter. Returnerer null, hvis karakteren mangler
     * eller ikke har et inventar.
     */
    public Integer getInventoryIdForCharacter(int characterID) throws SQLException {
        if (characterID <= 0) {
            return null;}
        for (Character character : characterRepository.getAllCharacters()) {
            if (character.getId() == characterID) {
                return inventoryRepository.getInventoryIdByCharacter(characterID);}}
        return null;}
}
