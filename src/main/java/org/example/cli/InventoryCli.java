
package org.example.cli;

import org.example.service.InventoryService;
import org.example.service.ItemService;
import org.example.service.EquipmentService;
import org.example.model.items.Item;

import java.sql.SQLException;
import java.util.List;
import java.util.Scanner;

public class InventoryCli {

    private final Scanner input;
    private final InventoryService inventoryService;
    private final ItemService itemService;
    private final EquipmentService equipmentService;

    public InventoryCli(Scanner input,
                        InventoryService inventoryService,
                        ItemService itemService,
                        EquipmentService equipmentService) {

        this.input = input;
        this.inventoryService = inventoryService;
        this.itemService = itemService;
        this.equipmentService = equipmentService;
    }

    private String ask(String prompt) {
        System.out.print(prompt + ": ");
        return input.nextLine().strip();
    }


    public void run() {
        while (true) {
            System.out.println("""

                ===== INVENTORY =====
                1. Show inventory
                2. Add item
                3. Remove item
                4. Find item
                5. Sort items
                6. Equip weapon
                7. Show equipment
                0. Back to main menu
                """);

            try {
                switch (ask("Choose")) {
                    case "1" -> showInventory();
                    case "2" -> addItem();
                    case "3" -> removeItem();
                    case "4" -> findItem();
                    case "5" -> sortItems();
                    case "6" -> equipWeapon();
                    case "7" -> showEquipment();
                    case "0" -> {
                        return;
                    }
                    default -> System.out.println("Choose from 0 to 7.");
                }

            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");

            } catch (IllegalArgumentException | UnsupportedOperationException e) {
                System.out.println(e.getMessage());

            } catch (SQLException e) {
                System.out.println("Database error: " + e.getMessage());

            } catch (java.util.NoSuchElementException e) {
                return;
            }
        }
    }


    private void showInventory() throws SQLException{
            List<Item> items = inventoryService.getInventoryItems();

        System.out.println("\n===== YOUR INVENTORY =====");

        if (items.isEmpty()) {
            System.out.println("Your inventory is empty.");
        } else {
            displayItems(items);
        }

        System.out.println("Used slots: " + inventoryService.getUsedSlots());
        System.out.println("Remaining slots: " + inventoryService.getRemainingSlots());
        System.out.println("Current weight: " + inventoryService.getCurrentWeight());
    }

    private void addItem() throws SQLException {
        int itemID = Integer.parseInt(ask("Item ID"));
        int quantity = Integer.parseInt(ask("Quantity"));

        boolean added = inventoryService.addItem(itemID, quantity);

        if (added) {
            System.out.println("Item added to inventory.");
        } else {
            System.out.println("Item could not be added.");
        }
    }

    private void removeItem() throws SQLException{
        int itemID = Integer.parseInt(ask("Item ID"));
        int quantity = Integer.parseInt(ask("Quantity"));

        boolean removed = inventoryService.removeItem(itemID, quantity);

        if (removed) {
            System.out.println("Item removed from inventory.");
        } else {
            System.out.println("Item could not be removed.");
        }
    }

    private void findItem() throws SQLException {
        String search = ask("Enter item name");

        List<Item> items = itemService.searchItems(search);

        System.out.println("\n===== SEARCH RESULTS =====");

        if (items.isEmpty()) {
            System.out.println("No items found.");
        } else {
            displayItems(items);
        }
    }

    private void sortItems() throws SQLException {
        System.out.println("""
                
                ===== SORT ITEMS =====
                1. Sort by category
                2. Sort by name
                3. Sort by weight
                """);

        String choice = ask("Choose sorting method");

        List<Item> sortedItems;

        switch (choice) {
            case "1" -> sortedItems = itemService.sortItemsByCategory();
            case "2" -> sortedItems = itemService.sortItemsByName();
            case "3" -> sortedItems = itemService.sortItemsByWeight();
            default -> {
                System.out.println("Invalid sorting choice.");
                return;
            }
        }

        System.out.println("\n===== SORTED ITEMS =====");
        displayItems(sortedItems);
    }

    private void equipWeapon() throws SQLException {
        int itemID = Integer.parseInt(ask("Weapon ID"));

        Item item = itemService.getItem(itemID);

        if (item == null) {
            System.out.println("Item not found.");
            return;
        }

        if (item.getCategory() != org.example.model.items.Category.WEAPONS) {
            System.out.println("This item is not a weapon.");
            return;
        }

        equipmentService.equipItem(item);

        System.out.println("Weapon equipped.");
    }

    private void showEquipment() {
        System.out.println("\n===== EQUIPMENT =====");

        Item primary = equipmentService.getPrimaryHand();
        Item offHand = equipmentService.getOffHand();

        System.out.println("Primary hand: " +
                (primary == null ? "Empty" : primary.getName()));

        System.out.println("Off-hand: " +
                (offHand == null ? "Empty" : offHand.getName()));
    }

    private void displayItems(List<Item> items) {
        for (Item item : items) {
            System.out.println(
                    "ID: " + item.getId()
                            + " | Name: " + item.getName()
                            + " | Category: " + item.getCategory()
                            + " | Weight: " + item.getWeight()
            );
        }
    }
}
