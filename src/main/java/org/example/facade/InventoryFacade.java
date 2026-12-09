
package org.example.facade;

import org.example.model.Character;
import org.example.model.items.Item;
import org.example.model.Inventory;
import org.example.repository.CharacterRepository;
import org.example.repository.InventoryRepository;
import org.example.service.EquipmentService;
import org.example.service.InventoryService;
import org.example.service.ItemService;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class InventoryFacade {

    private final CharacterRepository characterRepository;
    private final InventoryRepository inventoryRepository;
    private final ItemService itemService;

    private final Map<Integer, EquipmentService> equipmentServices =
            new HashMap<>();

    private InventoryService inventoryService;
    private EquipmentService equipmentService;

    public InventoryFacade(
            CharacterRepository characterRepository,
            InventoryRepository inventoryRepository,
            ItemService itemService) {

        this.characterRepository = characterRepository;
        this.inventoryRepository = inventoryRepository;
        this.itemService = itemService;
    }

    // =========================
    // CHARACTERS
    // =========================

    public List<Character> getAllCharacters() throws SQLException {
        return characterRepository.getAllCharacters();
    }

    public boolean selectCharacter(int characterID) throws SQLException {

        Integer inventoryID =
                inventoryRepository.getInventoryIdByCharacter(characterID);

        if (inventoryID == null) {
            inventoryService = null;
            equipmentService = null;
            return false;
        }

        inventoryService = new InventoryService(inventoryID);

        equipmentService = equipmentServices.computeIfAbsent(
                characterID,
                id -> new EquipmentService()
        );

        return true;
    }

    // =========================
    // INVENTORY
    // =========================

    public Inventory getInventory() throws SQLException {
        return inventoryService.getInventory();
    }

    public boolean unlockSlots(int additionalSlots) throws SQLException {
        return inventoryService.unlockSlots(additionalSlots);
    }

    public List<Item> getInventoryItems() throws SQLException {
        return inventoryService.getInventoryItems();
    }

    public boolean addItem(int itemID, int quantity) throws SQLException {
        return inventoryService.addItem(itemID, quantity);
    }

    public boolean removeItem(int itemID, int quantity) throws SQLException {

        boolean removed = inventoryService.removeItem(itemID, quantity);

        if (removed && !inventoryService.validateItemExists(itemID)) {
            equipmentService.unequipItem(itemID);
        }

        return removed;
    }

    public int getUsedSlots() throws SQLException {
        return inventoryService.getUsedSlots();
    }

    public int getRemainingSlots() throws SQLException {
        return inventoryService.getRemainingSlots();
    }

    public BigDecimal getCurrentWeight() throws SQLException {
        return inventoryService.getCurrentWeight();
    }

    // =========================
    // ITEMS
    // =========================

    public Item getItem(int itemID) throws SQLException {
        return itemService.getItem(itemID);
    }

    public List<Item> getAllItems() throws SQLException {
        return itemService.getAllItems();
    }

    public List<Item> searchItems(String query) throws SQLException {
        return itemService.searchItems(query);
    }

    public List<Item> sortItemsByCategory() throws SQLException {
        return itemService.sortItemsByCategory();
    }

    public List<Item> sortItemsByName() throws SQLException {
        return itemService.sortItemsByName();
    }

    public List<Item> sortItemsByWeight() throws SQLException {
        return itemService.sortItemsByWeight();
    }

    // =========================
    // EQUIPMENT
    // =========================

    public void equipWeapon(int itemID) throws SQLException {

        Item item = itemService.getItem(itemID);

        if (item == null) {
            throw new IllegalArgumentException("Item not found.");
        }

        if (!inventoryService.validateItemExists(itemID)) {
            throw new IllegalArgumentException(
                    "You do not have this item in your inventory."
            );
        }

        equipmentService.equipWeapon(item);
    }

    public Item getPrimaryHand() {
        return equipmentService.getPrimaryHand();
    }

    public Item getOffHand() {
        return equipmentService.getOffHand();
    }
}
