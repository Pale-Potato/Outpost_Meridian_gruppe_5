package org.example.service;

import org.example.model.Character;
import org.example.repository.CharacterRepository;
import org.example.repository.InventoryRepository;

import java.sql.SQLException;
import java.util.List;

// Henter karakterer og kontrollerer, om en karakter har et inventory at åbne. */
public class CharacterService {
    private final CharacterRepository characterRepository;
    private final InventoryRepository inventoryRepository;

    // Modtager de repositories, der bruges til karakter- og inventoryopslag. /
    public CharacterService(CharacterRepository characterRepository,
                            InventoryRepository inventoryRepository) {
        this.characterRepository = characterRepository;
        this.inventoryRepository = inventoryRepository;
    }


     public List<Character> getAllCharacters() throws SQLException {
     return characterRepository.getAllCharacters();
     }


     //Returnerer inventory-ID for en eksisterende karakter.
     //Returnerer null, hvis karakteren ikke findes eller ikke har et inventory.*/
    public Integer getInventoryIdForCharacter(int characterID) throws SQLException {
        if (characterID <= 0) {
            return null;}
        for (Character character : characterRepository.getAllCharacters()) {
            if (character.getId() == characterID) {
                return inventoryRepository.getInventoryIdByCharacter(characterID);}}
        return null;}
}
