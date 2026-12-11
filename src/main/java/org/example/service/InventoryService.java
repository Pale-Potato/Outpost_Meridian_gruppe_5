package org.example.service;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

import org.example.model.Inventory;
import org.example.model.items.Item;
import org.example.model.items.Stackable;
import org.example.repository.InventoryRepository;
import org.example.repository.ItemRepository;

public class InventoryService {
    public static final BigDecimal MAX_WEIGHT = new BigDecimal("60.00");
    public static final int START_SLOTS = 40;
    public static final int MAX_SLOTS = 160;
    private static final int DEFAULT_MAX_STACK_SIZE = 5;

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

    public boolean validateInventoryExists() throws SQLException {
        return repository.inventoryExists(inventoryID);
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

    public BigDecimal getCurrentWeight() throws SQLException {
        return repository.getCurrentWeight(inventoryID);
    }

    public boolean hasEnoughWeightCapacity(Item item, int quantity) throws SQLException {
        if (item == null || item.getWeight() == null || quantity <= 0) {
            return false;
        }

        BigDecimal currentWeight = getCurrentWeight();
        BigDecimal addedWeight = item.getWeight().multiply(BigDecimal.valueOf(quantity));
        BigDecimal totalWeight = currentWeight.add(addedWeight);

        return validateWeight(totalWeight);
    }

    public boolean validateWeight(BigDecimal totalWeight) throws SQLException {
        if (totalWeight == null || totalWeight.compareTo(BigDecimal.ZERO) < 0) {
            return false;
        }

        Inventory inventory = getInventory();
        if (inventory == null) {
            return false;
        }

        return totalWeight.compareTo(inventory.getMaxWeight()) <= 0;
    }

    public int getUsedSlots() throws SQLException {
        int totalSlots = 0;
        Set<Integer> seenItemIds = new HashSet<>();

        for (Item item : getInventoryItems()) {
            if (item == null || !seenItemIds.add(item.getId())) {
                continue;
            }
            int qty = repository.getItemQuantity(inventoryID, item.getId());
            if (itemRepository.isItemStackable(item.getId())) {
                totalSlots += calculateUsedSlots(qty, getMaxStackSize(item));
            } else {
                totalSlots += qty;
            }
        }
        return totalSlots;
    }

    public boolean hasEnoughSlots(Item item, int quantity) throws SQLException {
        if (item == null || quantity <= 0) {
            return false;
        }
        int itemId = item.getId();
        if (!itemRepository.itemExists(itemId)) {
            return false;
        }

        int neededSlots = quantity;
        boolean stackable = itemRepository.isItemStackable(itemId);
        if (stackable) {
            int currentQuantity = repository.getItemQuantity(inventoryID, itemId);
            int maxStackSize = getMaxStackSize(item);

            int slotsBefore = calculateUsedSlots(currentQuantity, maxStackSize);
            int slotsAfter = calculateUsedSlots(currentQuantity + quantity, maxStackSize);
            neededSlots = slotsAfter - slotsBefore;
        }

        int usedSlots = getUsedSlots();
        int unlockedSlots = repository.getUnlockedSlots(inventoryID);
        return (long) usedSlots + neededSlots <= unlockedSlots;
    }

    private int getMaxStackSize(Item item) {
        if (item instanceof Stackable stackable && stackable.getMaxStackSize() > 0) {
            return stackable.getMaxStackSize();
        }
        return DEFAULT_MAX_STACK_SIZE;
    }

    private int calculateUsedSlots(int quantity, int maxStackSize) {
        if (quantity <= 0) {
            return 0;
        }
        return (quantity + maxStackSize - 1) / maxStackSize;
    }

    public boolean canStackItems(Item first, Item second) throws SQLException {
        if (first == null || second == null) {
            return false;
        }
        if (first.getId() != second.getId()) {
            return false;
        }

        return itemRepository.isItemStackable(first.getId());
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
