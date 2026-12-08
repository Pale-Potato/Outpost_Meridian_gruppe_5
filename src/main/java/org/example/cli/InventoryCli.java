package org.example.cli;

import org.example.facade.InventoryFacade;
import org.example.model.Inventory;
import org.example.model.items.Item;
import org.example.model.items.Category;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;
import java.util.Scanner;
import java.util.Map;
import java.util.LinkedHashMap;
import java.util.Locale;

public class InventoryCli {

    private final Scanner input;
    private final InventoryFacade facade;

    /**
     * Opretter menuen med brugerinput og facaden til inventarets handlinger.
     */
    public InventoryCli(Scanner input, InventoryFacade facade) {
        this.input = input;
        this.facade = facade;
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
8. Unlock additional slots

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
                    case "8" -> unlockSlots();
                    case "0" -> {
                        return;
                    }
                    default -> System.out.println("Choose from 0 to 8.");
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



    private void showInventory() throws SQLException {

        List<Item> items = facade.getInventoryItems();
        Inventory inventory = facade.getInventory();

        System.out.println("\n===== YOUR INVENTORY =====");

        if (items.isEmpty()) {
            System.out.println("Your inventory is empty.");
        } else {
            displayInventoryItems(items);
        }

        System.out.println("--------------------------------");

        System.out.println(
                "Total weight: "
                        + String.format(Locale.US, "%.1f",
                        facade.getCurrentWeight())
                        + " / " + inventory.getMaxWeight() + " kg"
        );

        System.out.println(
                "Used slots: "
                        + facade.getUsedSlots()
                        + " / " + inventory.getUnlockedSlots()
        );
    }

    private void addItem() throws SQLException {

        int itemID = Integer.parseInt(ask("Item ID"));
        int quantity = Integer.parseInt(ask("Quantity"));

        boolean added = facade.addItem(itemID, quantity);

        if (added) {
            System.out.println("Item added to inventory.");
        } else {
            System.out.println("Item could not be added.");
        }
    }

    private void removeItem() throws SQLException {

        int itemID = Integer.parseInt(ask("Item ID"));
        int quantity = Integer.parseInt(ask("Quantity"));

        boolean removed = facade.removeItem(itemID, quantity);

        if (removed) {
            System.out.println("Item removed from inventory.");
        } else {
            System.out.println("Item could not be removed.");
        }
    }

    private void findItem() throws SQLException {

        String search = ask("Enter item name");

        List<Item> items = facade.searchItems(search);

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
3. Sort by weight""");

        String choice = ask("Choose sorting method");

        // Get only items belonging to this character's inventory
        List<Item> sortedItems = facade.getInventoryItems();

        switch (choice) {
            case "1" ->
                    sortedItems.sort(
                            java.util.Comparator.comparing(
                                    item -> item.getCategory().name(),
                                    String.CASE_INSENSITIVE_ORDER
                            )
                    );

            case "2" ->
                    sortedItems.sort(
                            java.util.Comparator.comparing(
                                    Item::getName,
                                    String.CASE_INSENSITIVE_ORDER
                            )
                    );

            case "3" ->
                    sortedItems.sort(
                            java.util.Comparator.comparing(Item::getWeight)
                    );

            default -> {
                System.out.println("Invalid sorting choice.");
                return;
            }
        }

        System.out.println("\n===== SORTED INVENTORY =====");
        displayInventoryItems(sortedItems);
    }

    private void equipWeapon() throws SQLException {

        int itemID = Integer.parseInt(ask("Weapon ID"));

        facade.equipWeapon(itemID);

        System.out.println("Weapon equipped.");
    }

    private void showEquipment() {

        System.out.println("\n===== EQUIPMENT =====");

        Item primary = facade.getPrimaryHand();
        Item offHand = facade.getOffHand();

        System.out.println("Primary hand: " +
                (primary == null ? "Empty" : primary.getName()));

        System.out.println("Off-hand: " +
                (offHand == null ? "Empty" : offHand.getName()));
    }

    private void unlockSlots() throws SQLException {

        int additionalSlots = Integer.parseInt(
                ask("How many additional slots?")
        );

        boolean unlocked = facade.unlockSlots(additionalSlots);

        if (unlocked) {
            System.out.println("Additional slots unlocked.");
        } else {
            System.out.println("Could not unlock additional slots.");
        }
    }

    private void displayInventoryItems(List<Item> items) {

        Map<Integer, Integer> quantities = new LinkedHashMap<>();
        Map<Integer, Boolean> displayedItems = new LinkedHashMap<>();

        // Count consumables with the same ID
        for (Item item : items) {

            if (item.getCategory() == Category.CONSUMABLES) {
                quantities.merge(item.getId(), 1, Integer::sum);
            }
        }

        // Display inventory items
        for (Item item : items) {

            if (item.getCategory() == Category.CONSUMABLES) {

                int itemID = item.getId();

                if (!displayedItems.containsKey(itemID)) {

                    int quantity = quantities.get(itemID);
                    BigDecimal totalWeight = item.getWeight().multiply(BigDecimal.valueOf(quantity));

                    System.out.println(
                            item.getName()
                                    + " x" + quantity
                                    + " "
                                    + String.format(Locale.US, "%.1f", totalWeight)
                                    + " kg"
                    );

                    displayedItems.put(itemID, true);
                }

            } else {

                System.out.println(
                        item.getName()
                                + " x1 "
                                + String.format(Locale.US, "%.1f", item.getWeight())
                                + " kg"
                );
            }
        }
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