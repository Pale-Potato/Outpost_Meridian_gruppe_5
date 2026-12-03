//package org.example.cli;
//
//import org.example.service.InventoryService;
//import org.example.repository.InventoryRepository;
//
//import java.sql.SQLException;
//import java.util.Scanner;
//
//public class InventoryCli {
//
//    private final Scanner input;
//    private final InventoryService service;
//    private final InventoryRepository repository;
//
//    public InventoryCli(Scanner input, InventoryService service,
//                        InventoryRepository repository) {
//        this.input = input;
//        this.service = service;
//        this.repository = repository;
//    }
//
//    private String ask(String prompt) {
//        System.out.print(prompt + ": ");
//        return input.nextLine().strip();
//    }
//
//    public void run() {
//        while (true) {
//            System.out.println("""
//
//                    ===== OUTPOST MERIDIAN =====
//                    1. Show inventory
//                    2. Add item
//                    3. Remove item
//                    4. Find item
//                    5. Sort inventory
//                    6. Explore
//                    7. Equip weapon
//                    8. Equip armor
//                    9. Show equipment
//                    0. Exit
//                    """);
//
//            try {
//                switch (ask("Choose")) {
//                    case "1" -> showInventory();
//                    case "2" -> addItem();
//                    case "3" -> removeItem();
//                    case "4" -> findItem();
//                    case "5" -> sortInventory();
//                    case "6" -> explore();
//                    case "7" -> equipWeapon();
//                    case "8" -> equipArmor();
//                    case "9" -> showEquipment();
//                    case "0" -> {
//                        return;
//                    }
//                    default -> System.out.println("Choose from 0 to 9.");
//                }
//
//            } catch (NumberFormatException e) {
//                System.out.println("Please enter a valid number.");
//
//            } catch (IllegalArgumentException | UnsupportedOperationException e) {
//                System.out.println(e.getMessage());
//
//            } catch (SQLException e) {
//                System.out.println("Database error: " + e.getMessage());
//
//            } catch (java.util.NoSuchElementException e) {
//                return;
//            }
//        }
//    }
//
//    private void showInventory() throws SQLException {
//        service.showInventory();
//    }
//
//    private void addItem() throws SQLException {
//        int itemID = Integer.parseInt(ask("Item ID"));
//        int quantity = Integer.parseInt(ask("Quantity"));
//
//        service.addItem(itemID, quantity);
//    }
//
//    private void removeItem() throws SQLException {
//        int itemID = Integer.parseInt(ask("Item ID"));
//        int quantity = Integer.parseInt(ask("Quantity"));
//
//        service.removeItem(itemID, quantity);
//    }
//
//    private void findItem() throws SQLException {
//        int itemID = Integer.parseInt(ask("Item ID"));
//
//        service.findItem(itemID);
//    }
//
//    private void sortInventory() throws SQLException {
//        service.sortInventory();
//    }
//
//    private void explore() throws SQLException {
//        System.out.println("You begin exploring...");
//        service.explore();
//    }
//
//    private void equipWeapon() throws SQLException {
//        int itemID = Integer.parseInt(ask("Weapon ID"));
//
//        if (service.hasWeaponConflict(itemID)) {
//            String answer = ask(
//                    "This weapon will replace an equipped weapon. Continue? (yes/no)"
//            );
//
//            if (!answer.equalsIgnoreCase("yes")) {
//                System.out.println("Weapon unchanged.");
//                return;
//            }
//        }
//
//        service.equipWeapon(itemID);
//        System.out.println("Weapon equipped.");
//    }
//
//    private void equipArmor() throws SQLException {
//        int itemID = Integer.parseInt(ask("Armor ID"));
//
//        if (service.hasArmorConflict(itemID)) {
//            String answer = ask(
//                    "This will replace armor in the same slot. Continue? (yes/no)"
//            );
//
//            if (!answer.equalsIgnoreCase("yes")) {
//                System.out.println("Armor unchanged.");
//                return;
//            }
//        }
//
//        service.equipArmor(itemID);
//        System.out.println("Armor equipped.");
//    }
//
//    private void showEquipment() throws SQLException {
//        service.showEquipment();
//    }
//}
