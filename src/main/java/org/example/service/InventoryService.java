package org.example.service;

import org.example.model.*;
import org.example.model.items.*;

import org.example.repository.InventoryRepository;
import org.example.repository.ItemRepository;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class InventoryService {
    public static final double MAX_WEIGHT = 60.0;
    public static final int START_SLOTS = 40;
    public static final int MAX_SLOTS = 160;

    private final InventoryRepository repository;
    private final ItemRepository itemRepository;
    private final int inventoryID;
    private final List<Item> items = new ArrayList<>();
    private final List<Item> equippedItems = new ArrayList<>();
    private int unlockedSlots = START_SLOTS;


    //Opretter servicen
    public InventoryService(int inventoryID) {
        this(new InventoryRepository(), new ItemRepository(), inventoryID);
    }

    //Kontrollerer at den har modtaget et repository og gemmer det i sevicens felt
    public InventoryService(InventoryRepository repository, ItemRepository itemRepository, int inventoryID) {

        if (repository == null || itemRepository == null) {
            throw new NullPointerException();
        }

        this.repository = repository;
        this.itemRepository = itemRepository;
        this.inventoryID = inventoryID;
    }


    public Inventory getInventory() {
        List<Item> itemsCopy = new ArrayList<>(items);
        Inventory inventory = new Inventory(itemsCopy, MAX_SLOTS, MAX_WEIGHT, unlockedSlots);
        return inventory;
    }

    public boolean validateInventoryExists(Inventory inventory) {
        if (inventory == null) {
            return false;
        }
        return true;
    }

    public List<Item> getInventoryItems() {
        List<Item> itemsCopy = new ArrayList<>(items);
        return itemsCopy;
    }


    public boolean addItem(int itemId, int quantity) throws SQLException {
        Item item = itemRepository.getItemById(itemId);
        boolean added = addItem(item, quantity);
        return added;
    }

    public boolean addItem(Item item) throws  SQLException{
        boolean added = addItem(item, 1);
        return added;
    }

    public boolean addItem(Item item, int quantity) throws SQLException {
        boolean canAdd = validateCanAddItem(item, quantity);
        if (canAdd == false) {
            return false;
        }
        for (int i = 0; i < quantity; i++) {
            items.add(item);
        }
        return true;
    }

    public boolean validateCanAddItem(Item item, int quantity) throws SQLException {

//        if (item instanceof SpecialItem) {
//            return false;
//        }
        if (item == null || quantity <= 0) {
            return false;
        }
        boolean validQuantity = validateQuantity(quantity);
        if (validQuantity == false) {
            return false;
        }
        boolean enoughWeightCapacity = hasEnoughWeightCapacity(item, quantity);
        if (enoughWeightCapacity == false) {
            return false;
        }
        boolean enoughSlots = hasEnoughSlots(item, quantity);
        return enoughSlots;
    }

    public boolean removeItem(int itemId) {
        boolean removed = removeItem(itemId, 1);
        return removed;
    }

    public boolean removeItem(int itemId, int quantity) {
        boolean validQuantity = validateQuantity(quantity);
        if (validQuantity == false) {
            return false;
        }
        int currentQuantity = countItems(itemId);
        if (currentQuantity < quantity) {
            return false;
        }
//håndtere pladsen i arrayliste
        int removed = 0;
        int index = 0;
        while (removed < quantity) {
            Item item = items.get(index);
            if (item.getId() == itemId) {
                items.remove(index);
                removed++;
            } else {
                index++;
            }
        }
        return true;
    }

    public boolean updateItemQuantity(int itemId, int newQuantity) throws SQLException{
        if (newQuantity < 0) {
            return false;
        }
        boolean itemExists = validateItemExists(itemId);
        if (itemExists == false) {
            return false;
        }
        int currentQuantity = countItems(itemId);
        if (newQuantity == currentQuantity) {
            return true;
        }
        if (newQuantity < currentQuantity) {
            int quantityToRemove = currentQuantity - newQuantity;
            boolean removed = removeItem(itemId, quantityToRemove);
            return removed;
        }
        Item item = findItem(itemId);
        int quantityToAdd = newQuantity - currentQuantity;
        boolean added = addItem(item, quantityToAdd);
        return added;
    }

    public boolean validateQuantity(int quantity) {
        if (quantity <= 0) {
            return false;
        }
        return true;
    }

    private int countItems(int itemId) {
        int count = 0;
        for (Item item : items) {
            if (item.getId() == itemId) {
                count++;
            }
        }
        return count;
    }


    public boolean validateItemExists(int itemId) {
        Item item = findItem(itemId);
        if (item == null) {
            return false;
        }
        return true;
    }

    private Item findItem(int itemId) {
        for (Item item : items) {
            if (item.getId() == itemId) {
                return item;
            }
        }
        return null;
    }


    public double getCurrentWeight() {
        BigDecimal totalWeight = carriedWeight();
        double weight = totalWeight.doubleValue();
        return weight;
    }

    private BigDecimal carriedWeight() {
        BigDecimal total = BigDecimal.ZERO;
        for (Item item : items) {
            BigDecimal itemWeight = BigDecimal.valueOf(item.getWeight());
            total = total.add(itemWeight);
        }
        for (Item item : equippedItems) {
            BigDecimal itemWeight = BigDecimal.valueOf(item.getWeight());
            total = total.add(itemWeight);
        }
        return total;
    }

    public boolean hasEnoughWeightCapacity(Item item, int quantity) throws SQLException {
        if (item == null || quantity <= 0) {
            return false;
        }

        double currentWeight = repository.getCurrentWeight(inventoryID);
        double addedWeight = item.getWeight() * quantity;
        double newWeight = currentWeight + addedWeight;

        return validateWeight(newWeight);
    }

    public boolean validateWeight(double totalWeight) {
        boolean finiteWeight = Double.isFinite(totalWeight);
        if (finiteWeight == false) {
            return false;
        }
        if (totalWeight < 0) {
            return false;
        }
        if (totalWeight > MAX_WEIGHT) {
            return false;
        }
        return true;
    }


    public int getUsedSlots() {
        int usedSlots = countSlots(items);
        return usedSlots;
    }

    private int countSlots(List<Item> content) {
        Set<Integer> stackIds = new HashSet<>();
        int slots = 0;
        for (Item item : content) {
            boolean stackable = isStackable(item);
            if (stackable == true) {
                int itemId = item.getId();
                boolean alreadyCounted = stackIds.contains(itemId);
                if (alreadyCounted == false) {
                    stackIds.add(itemId);
                    slots++;
                }
            } else {
                slots++;
            }
        }
        return slots;
    }


    public boolean hasEnoughSlots(Item item, int quantity) throws SQLException {
        if (item == null || quantity <= 0) {
            return false;
        }

        int usedSlots = repository.getUsedSlots(inventoryID);
        int unlockedSlots = repository.getUnlockedSlots(inventoryID);

        int neededSlots = quantity;

        if (isStackable(item)) {
            if (repository.itemIsInInventory(inventoryID, item.getId())) {
                neededSlots = 0;
            } else {
                neededSlots = 1;
            }
        }

        return usedSlots + neededSlots <= unlockedSlots;
    }

    public boolean canStackItems(Item first, Item second) {
        if (first == null) {
            return false;
        }
        if (second == null) {
            return false;
        }
        if (first.getId() != second.getId()) {
            return false;
        }
        boolean firstStackable = isStackable(first);
        if (firstStackable == false) {
            return false;
        }
        boolean secondStackable = isStackable(second);
        if (secondStackable == false) {
            return false;
        }
        return true;
    }

    private boolean isStackable(Item item) {
        if (item instanceof Stackable) {
            Stackable stackableItem = (Stackable) item;
            boolean stackable = stackableItem.stackable();
            return stackable;
        }
        return false;
    }

    public int getRemainingSlots() {
        int usedSlots = getUsedSlots();
        int remainingSlots = unlockedSlots - usedSlots;
        return remainingSlots;
    }

    public boolean unlockSlots(int additionalSlots) {
        if (additionalSlots <= 0) {
            return false;
        }
        int slotsAvailableToUnlock = MAX_SLOTS - unlockedSlots;
        if (additionalSlots > slotsAvailableToUnlock) {
            return false;
        }
        unlockedSlots = unlockedSlots + additionalSlots;
        return true;
    }

    public boolean validateSlots(int usedSlots) {
        if (usedSlots < 0) {
            return false;
        }
        if (usedSlots > unlockedSlots) {
            return false;
        }
        return true;
    }

    public boolean validateUnlockedSlots(int slots) {
        boolean validMaximum = validateMaxSlots(slots);
        if (validMaximum == false) {
            return false;
        }
        int usedSlots = getUsedSlots();
        if (slots < usedSlots) {
            return false;
        }
        return true;
    }

    public boolean validateMaxSlots(int maxSlots) {
        if (maxSlots < 0) {
            return false;
        }
        if (maxSlots > MAX_SLOTS) {
            return false;
        }
        return true;
    }


    public List<Item> getEquippedItems() {
        List<Item> equipmentCopy = new ArrayList<>(equippedItems);
        return equipmentCopy;
    }


//    public boolean canEquipItem(Item candidate) {
//        if (candidate == null) {
//            return false;
//        }
//        if (candidate instanceof Weapon) {
//            Weapon weapon = (Weapon) candidate;
//            if (weapon.getHandtype() == null) {
//                return false;
//            }
//        } else if (candidate instanceof Armor == false) {
//            return false;
//        }
//        if (items.contains(candidate) == false) {
//            return false;
//        }
//        List<Item> nextItems = new ArrayList<>(items);
//        nextItems.remove(candidate);
//        for (Item equipped : equippedItems) {
//            if (conflicts(equipped, candidate)) {
//                nextItems.add(equipped);
//            }
//        }
//        int requiredSlots = countSlots(nextItems);
//        if (requiredSlots > unlockedSlots) {
//            return false;
//        }
//        double currentWeight = getCurrentWeight();
//        boolean validWeight = validateWeight(currentWeight);
//        return validWeight;
//    }

//    private boolean conflicts(Item first, Item second) {
//        if (first instanceof Armor && second instanceof Armor) {
//            Armor current = (Armor) first;
//            Armor candidate = (Armor) second;
//            if (current.getArmorType() == candidate.getArmorType()) {
//                return true;
//            }
//            return false;
//        }
//        if (first instanceof Weapon && second instanceof Weapon) {
//            Weapon current = (Weapon) first;
//            Weapon candidate = (Weapon) second;
//            HandType firstHandType = current.getHandtype();
//            HandType secondHandType = candidate.getHandtype();
//            if (firstHandType == HandType.TWO_HANDED) {
//                return true;
//            }
//            if (secondHandType == HandType.TWO_HANDED) {
//                return true;
//            }
//            if (firstHandType == secondHandType) {
//                return true;
//            }
//        }
//        return false;
//    }

//    public boolean equipItem(Item candidate) {
//        boolean canEquip = canEquipItem(candidate);
//        if (canEquip == false) {
//            return false;
//        }
//        items.remove(candidate);
//        int index = 0;
//        while (index < equippedItems.size()) {
//            Item equipped = equippedItems.get(index);
//            boolean returnToInventory = conflicts(equipped, candidate);
//            if (returnToInventory == true) {
//                items.add(equipped);
//                equippedItems.remove(index);
//            } else {
//                index++;
//            }
//        }
//        equippedItems.add(candidate);
//        return true;
//    }
}
