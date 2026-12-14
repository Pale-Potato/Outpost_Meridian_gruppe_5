package org.example;

import org.example.cli.MenuCli;
import org.example.facade.InventoryFacade;
import org.example.repository.CharacterRepository;
import org.example.repository.InventoryRepository;
import org.example.service.ItemService;
import org.example.service.CharacterService;
import org.example.repository.ItemRepository;

import java.util.Scanner;

public class Main {

    /**
     * Opretter services og facade og starter hovedmenuen. Lukker for input, når menuen
     * afsluttes.
     */
    public static void main(String[] args) {

        Scanner input = new Scanner(System.in);

        CharacterRepository characterRepository =
                new CharacterRepository();

        InventoryRepository inventoryRepository =
                new InventoryRepository();

        ItemService itemService =
                new ItemService(new ItemRepository());

        CharacterService characterService = new CharacterService(
                characterRepository, inventoryRepository
        );

        InventoryFacade facade = new InventoryFacade(characterService, itemService);

        MenuCli menuCli = new MenuCli(input, facade);

        menuCli.run();

        input.close();
    }
}