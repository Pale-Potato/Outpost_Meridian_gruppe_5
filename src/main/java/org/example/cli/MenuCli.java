package org.example.cli;

import org.example.model.Character;
import org.example.facade.InventoryFacade;

import java.sql.SQLException;
import java.util.List;
import java.util.Scanner;

public class MenuCli {

    private final Scanner input;
    private final InventoryFacade facade;

    public MenuCli(Scanner input, InventoryFacade facade) {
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
                    ===== OUTPOST MERIDIAN =====
                    1. Choose character
                    2. Exploration
                    0. Exit
                    """);

            switch (ask("Choose")) {

                case "1" -> chooseCharacter();

                case "2" ->
                        System.out.println("Exploration coming soon.");

                case "0" -> {
                    return;
                }

                default ->
                        System.out.println("Choose from 0 to 2.");
            }
        }
    }

    private void chooseCharacter() {

        try {

            List<Character> characters = facade.getAllCharacters();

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

    private void openInventory(Character character) {

        try {

            boolean selected =
                    facade.selectCharacter(character.getId());

            if (!selected) {
                System.out.println(
                        "This character does not have an inventory."
                );
                return;
            }

            InventoryCli inventoryCli =
                    new InventoryCli(input, facade);

            inventoryCli.run();

        } catch (SQLException e) {

            System.out.println("Database error: " + e.getMessage());
        }
    }
}
