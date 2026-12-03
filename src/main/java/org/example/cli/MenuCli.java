
package org.example.cli;

import java.util.Scanner;

public class MenuCli {

    private final Scanner input;
    private final InventoryCli inventoryCli;

    public MenuCli(Scanner input, InventoryCli inventoryCli) {
        this.input = input;
        this.inventoryCli = inventoryCli;
    }

    private String ask(String prompt) {
        System.out.print(prompt + ": ");
        return input.nextLine().strip();
    }

    public void run() {
        while (true) {
            System.out.println("""

                    ===== OUTPOST MERIDIAN =====
                    1. Inventory
                    2. Exploration
                    0. Exit
                    """);

            switch (ask("Choose")) {
                case "1" -> inventoryCli.run();
                case "2" -> System.out.println("Exploration coming soon.");
                case "0" -> {
                    return;
                }
                default -> System.out.println("Choose from 0 to 2.");
            }
        }
    }
}
