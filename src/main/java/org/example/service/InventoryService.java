package org.example.service;

import org.example.model.Inventory;
import org.example.model.items.Item;
import org.example.model.items.Stackable;
import org.example.repository.InventoryRepository;
import org.example.repository.ItemRepository;

import java.sql.SQLException;
import java.util.List;
import java.util.Objects;

public class InventoryService {
    public static final double MAX_WEIGHT = 60.0;
    public static final int START_SLOTS = 40;
    public static final int MAX_SLOTS = 160;

    private final InventoryRepository repository;
    private final ItemRepository itemRepository;
    private final int inventoryID;

    public InventoryService(int inventoryID) {
        this(new InventoryRepository(), new ItemRepository(), inventoryID);
    }

    public InventoryService(InventoryRepository repository, ItemRepository itemRepository, int inventoryID) {
        this.repository = Objects.requireNonNull(repository);
        this.itemRepository = Objects.requireNonNull(itemRepository);
        this.inventoryID = inventoryID;
    }

    public Inventory getInventory() throws SQLException {
        return repository.getInventoryById(inventoryID);
    }

    public boolean validateInventoryExists(Inventory inventory) {
        return inventory != null;
    }

    public List<Item> getInventoryItems() throws SQLException {
        return repository.getInventoryItems(inventoryID);
    }

    public boolean addItem(int itemId, int quantity) throws SQLException {
        Item item = itemRepository.getItemById(itemId);
        if (!validateCanAddItem(item, quantity)) {
            return false;
        }
        repository.addItem(inventoryID, itemId, quantity);
        return true;
    }

    public boolean addItem(Item item) throws SQLException {
        return addItem(item, 1);
    }

    public boolean addItem(Item item, int quantity) throws SQLException {
        // Hent de aktuelle egenskaber fra databasen før validering.
        return item != null && addItem(item.getId(), quantity);
    }

    public boolean validateCanAddItem(Item item, int quantity) throws SQLException {
        return item != null && validateQuantity(quantity)
                && hasEnoughWeightCapacity(item, quantity)
                && hasEnoughSlots(item, quantity);
    }

    public boolean removeItem(int itemId) throws SQLException {
        return removeItem(itemId, 1);
    }

    public boolean removeItem(int itemId, int quantity) throws SQLException {
        if (!validateQuantity(quantity) || repository.getItemQuantity(inventoryID, itemId) < quantity) {
            return false;
        }
        return repository.removeItem(inventoryID, itemId, quantity);
    }

    public boolean updateItemQuantity(int itemId, int newQuantity) throws SQLException {
        if (newQuantity < 0 || !validateItemExists(itemId)) {
            return false;
        }
        int currentQuantity = repository.getItemQuantity(inventoryID, itemId);
        if (newQuantity == currentQuantity) {
            return true;
        }
        if (newQuantity < currentQuantity) {
            return removeItem(itemId, currentQuantity - newQuantity);
        }
        return addItem(itemId, newQuantity - currentQuantity);
    }

    public boolean validateQuantity(int quantity) {
        return quantity > 0;
    }

    public boolean validateItemExists(int itemId) throws SQLException {
        return repository.itemIsInInventory(inventoryID, itemId);
    }

    public double getCurrentWeight() throws SQLException {
        return repository.getCurrentWeight(inventoryID);
    }

    public boolean hasEnoughWeightCapacity(Item item, int quantity) throws SQLException {
        return item != null && quantity > 0
                && validateWeight(getCurrentWeight() + item.getWeight() * quantity);
    }

    public boolean validateWeight(double totalWeight) throws SQLException {
        Inventory inventory = getInventory();
        return inventory != null && Double.isFinite(totalWeight)
                && totalWeight >= 0 && totalWeight <= inventory.getMaxWeight();
    }

    public int getUsedSlots() throws SQLException {
        return repository.getUsedSlots(inventoryID);
    }

    public boolean hasEnoughSlots(Item item, int quantity) throws SQLException {
        if (item == null || quantity <= 0) {
            return false;
        }
        int neededSlots = quantity;
        if (item instanceof Stackable) {
            neededSlots = repository.itemIsInInventory(inventoryID, item.getId()) ? 0 : 1;
        }
        return (long) getUsedSlots() + neededSlots <= repository.getUnlockedSlots(inventoryID);
    }

    public boolean canStackItems(Item first, Item second) {
        return first != null && second != null && first.getId() == second.getId()
                && first instanceof Stackable && second instanceof Stackable;
    }

    public int getRemainingSlots() throws SQLException {
        return repository.getUnlockedSlots(inventoryID) - getUsedSlots();
    }

    public boolean unlockSlots(int additionalSlots) throws SQLException {
        return additionalSlots > 0 && repository.unlockSlots(inventoryID, additionalSlots);
    }

    public boolean validateSlots(int usedSlots) throws SQLException {
        Inventory inventory = getInventory();
        return inventory != null && usedSlots >= 0 && usedSlots <= inventory.getUnlockedSlots();
    }

    public boolean validateUnlockedSlots(int slots) throws SQLException {
        return validateMaxSlots(slots) && slots >= getUsedSlots();
    }

    public boolean validateMaxSlots(int maxSlots) throws SQLException {
        Inventory inventory = getInventory();
        return inventory != null && maxSlots >= 0 && maxSlots <= inventory.getMaxSlots();
    }
}
