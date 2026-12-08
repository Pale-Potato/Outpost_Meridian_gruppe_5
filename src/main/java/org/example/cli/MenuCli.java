package org.example.cli;

import org.example.model.Character;
import org.example.facade.InventoryFacade;
import org.example.repository.CharacterRepository;
import org.example.repository.InventoryRepository;
import org.example.service.InventoryService;
import org.example.service.ItemService;
import org.example.service.EquipmentService;

import java.sql.SQLException;
import java.util.List;
import java.util.Scanner;
import java.util.HashMap;
import java.util.Map;

public class MenuCli {

    private final Scanner input;
    private final CharacterRepository characterRepository;
    private final InventoryRepository inventoryRepository;
    private final ItemService itemService;

    private final Map<Integer, EquipmentService> equipmentServices =
            new HashMap<>();

    public MenuCli(Scanner input,
                   CharacterRepository characterRepository,
                   InventoryRepository inventoryRepository,
                   ItemService itemService) {

        this.input = input;
        this.characterRepository = characterRepository;
        this.inventoryRepository = inventoryRepository;
        this.itemService = itemService;
    }

    private String ask(String prompt) {
        System.out.print(prompt + ": ");
        return input.nextLine().strip();
    }

    public void run() {

        while (true) {

            System.out.println("""
                    ===== OUTPOST MERIDIAN =====
                    1. Choose character
                    2. Exploration
                    0. Exit
                    """);

            switch (ask("Choose")) {

                case "1" -> chooseCharacter();

                case "2" -> System.out.println("Exploration coming soon.");

                case "0" -> {
                    return;
                }

                default -> System.out.println("Choose from 0 to 2.");
            }
        }
    }

    private void chooseCharacter() {

        try {

            List<Character> characters =
                    characterRepository.getAllCharacters();

            System.out.println("\n===== SELECT CHARACTER =====");

            for (int i = 0; i < characters.size(); i++) {

                System.out.println(
                        (i + 1) + ". " + characters.get(i).getName()
                );
            }

            System.out.println("0. Back");

            int choice = Integer.parseInt(ask("Choose"));

            if (choice == 0) {
                return;
            }

            if (choice < 1 || choice > characters.size()) {
                System.out.println("Invalid character choice.");
                return;
            }

            Character selectedCharacter = characters.get(choice - 1);

            System.out.println(
                    "\nWelcome, " + selectedCharacter.getName() + "!"
            );

            openInventory(selectedCharacter);

        } catch (NumberFormatException e) {

            System.out.println("Please enter a valid number.");

        } catch (SQLException e) {

            System.out.println("Database error: " + e.getMessage());
        }
    }

    private void openInventory(Character character) throws SQLException {

        // Find karakterens inventory
        Integer inventoryID =
                inventoryRepository.getInventoryIdByCharacter(character.getId());

        if (inventoryID == null) {
            System.out.println("This character does not have an inventory.");
            return;
        }

        // Opret en InventoryService til karakteren
        InventoryService inventoryService =
                new InventoryService(inventoryID);

        // Genbrug karakterens EquipmentService
        EquipmentService equipmentService =
                equipmentServices.computeIfAbsent(
                        character.getId(),
                        id -> new EquipmentService()
                );

        // Saml karakterens services i facaden og genbrug det eksisterende udstyr.
        InventoryFacade facade = new InventoryFacade(
                inventoryService,
                itemService,
                equipmentService
        );

        // Inventarmenuen bruger facaden til sine handlinger.
        InventoryCli inventoryCli = new InventoryCli(input, facade);

        // Start inventory-menuen
        inventoryCli.run();
    }
}