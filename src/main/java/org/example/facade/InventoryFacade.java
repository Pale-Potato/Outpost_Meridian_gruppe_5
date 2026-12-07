package org.example.facade;

import org.example.model.items.Item;
import org.example.repository.ItemRepository;
import org.example.service.EquipmentService;
import org.example.service.InventoryService;
import org.example.service.ItemService;

import java.sql.SQLException;
import java.util.List;

public class InventoryFacade {

    private final InventoryService inventoryService;
    private final ItemService itemService;
    private final EquipmentService equipmentService;

    public InventoryFacade(int inventoryID) {

        this.inventoryService = new InventoryService(inventoryID);
        this.itemService = new ItemService(new ItemRepository());
        this.equipmentService = new EquipmentService();
    }

    // =========================
    // INVENTORY
    // =========================

    public List<Item> getInventoryItems() throws SQLException {
        return inventoryService.getInventoryItems();
    }

    public boolean addItem(int itemID, int quantity) throws SQLException {
        return inventoryService.addItem(itemID, quantity);
    }

    public boolean removeItem(int itemID, int quantity) throws SQLException {
        return inventoryService.removeItem(itemID, quantity);
    }

    public int getUsedSlots() throws SQLException {
        return inventoryService.getUsedSlots();
    }

    public int getRemainingSlots() throws SQLException {
        return inventoryService.getRemainingSlots();
    }

    public double getCurrentWeight() throws SQLException {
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

    public void equipItem(Item item) {
        equipmentService.equipItem(item);
    }

    public Item getPrimaryHand() {
        return equipmentService.getPrimaryHand();
    }

    public Item getOffHand() {
        return equipmentService.getOffHand();
    }
}