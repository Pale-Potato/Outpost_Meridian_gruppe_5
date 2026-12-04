package org.example;

import org.example.cli.MenuCli;

import org.example.repository.CharacterRepository;
import org.example.repository.InventoryRepository;
import org.example.repository.ItemRepository;

import org.example.service.ItemService;

import java.util.Scanner;

public class Main {

    public static void main(String[] args) {

        Scanner input = new Scanner(System.in);

        CharacterRepository characterRepository = new CharacterRepository();

        InventoryRepository inventoryRepository = new InventoryRepository();

        ItemService itemService = new ItemService(new ItemRepository());

        MenuCli menuCli = new MenuCli(
                input,
                characterRepository,
                inventoryRepository,
                itemService
        );

        menuCli.run();

        input.close();
    }
}
