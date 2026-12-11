package org.example.facade;

import org.example.model.Character;
import org.example.model.items.Item;
import org.example.model.Inventory;
import org.example.repository.EquipmentRepository;
import org.example.service.CharacterService;
import org.example.service.EquipmentService;
import org.example.service.InventoryService;
import org.example.service.ItemService;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class InventoryFacade {

    private final CharacterService characterService;
    private final ItemService itemService;

    private final EquipmentRepository equipmentRepository =
            new EquipmentRepository();

    private final Map<Integer, EquipmentService> equipmentServices =
            new HashMap<>();

    private InventoryService inventoryService;
    private EquipmentService equipmentService;

    public InventoryFacade(
            CharacterService characterService,
            ItemService itemService) {

        this.characterService = characterService;
        this.itemService = itemService;
    }

    // =========================
    // CHARACTERS
    // =========================

    public List<Character> getAllCharacters() throws SQLException {
        return characterService.getAllCharacters();
    }

    /**
     * Bruger CharacterService til at kontrollere valget og finde inventory.
     * Skifter derefter de aktive services og genbruger karakterens udstyr.
     */
    public boolean selectCharacter(int characterID) throws SQLException {

        Integer inventoryID =
                characterService.getInventoryIdForCharacter(characterID);

        if (inventoryID == null) {
            inventoryService = null;
            equipmentService = null;
            return false;
        }

        inventoryService = new InventoryService(inventoryID);

        equipmentService = equipmentServices.computeIfAbsent(
                characterID,
                id -> new EquipmentService(
                        id,
                        itemService,
                        equipmentRepository
                )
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

    /**
     * Fjerner genstanden og beder derefter EquipmentService kontrollere udstyret.
     * Reglen for, hvornår udstyret skal fjernes, ligger i servicen.
     */
    public boolean removeItem(int itemID, int quantity) throws SQLException {

        boolean removed = inventoryService.removeItem(itemID, quantity);

        if (removed) {
            equipmentService.unequipIfMissingFromInventory(
                    itemID,
                    inventoryService
            );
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

    public List<Item> sortItemsByCategory(List<Item> items) {
        return itemService.sortItemsByCategory(items);
    }

    public List<Item> sortItemsByName(List<Item> items) {
        return itemService.sortItemsByName(items);
    }

    public List<Item> sortItemsByWeight(List<Item> items) {
        return itemService.sortItemsByWeight(items);
    }

    // =========================
    // EQUIPMENT
    // =========================

    public void equipWeapon(int itemID) throws SQLException {

        equipmentService.equipWeapon(itemID, inventoryService);
    }

    public Item getPrimaryHand() throws SQLException {
        return equipmentService.getPrimaryHand();
    }

    public Item getOffHand() throws SQLException {
        return equipmentService.getOffHand();
    }
}