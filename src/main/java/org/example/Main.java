package org.example;

import org.example.cli.MenuCli;
import org.example.cli.InventoryCli;

import org.example.service.InventoryService;
import org.example.service.ItemService;
import org.example.service.EquipmentService;

import org.example.repository.ItemRepository;

import java.util.Scanner;


public class Main {
    public static void main(String[] args) {
        Scanner input = new Scanner(System.in);

        // Inventory ID fra databasen
        int inventoryID = 1;

        // Opret services
        InventoryService inventoryService =
                new InventoryService(inventoryID);

        ItemService itemService =
                new ItemService(new ItemRepository());

        EquipmentService equipmentService =
                new EquipmentService();

        // Opret Inventory CLI
        InventoryCli inventoryCli = new InventoryCli(
                input,
                inventoryService,
                itemService,
                equipmentService
        );

        // Opret Menu CLI
        MenuCli menuCli = new MenuCli(
                input,
                inventoryCli
        );

        // Start programmet
        menuCli.run();

        input.close();
    }
}

