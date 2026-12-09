package org.example;

import org.example.cli.MenuCli;
import org.example.facade.InventoryFacade;
import org.example.repository.CharacterRepository;
import org.example.repository.InventoryRepository;
import org.example.service.ItemService;
import org.example.repository.ItemRepository;

import java.util.Scanner;

public class Main {

    public static void main(String[] args) {

        Scanner input = new Scanner(System.in);

        CharacterRepository characterRepository =
                new CharacterRepository();

        InventoryRepository inventoryRepository =
                new InventoryRepository();

        ItemService itemService =
                new ItemService(new ItemRepository());

        InventoryFacade facade = new InventoryFacade(
                characterRepository,
                inventoryRepository,
                itemService
        );

        MenuCli menuCli = new MenuCli(input, facade);

        menuCli.run();

        input.close();
    }
}