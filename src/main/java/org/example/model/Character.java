package org.example.model;

public class Character {
    private int id;
    private String name;
    private Inventory inventory;

    /**
     * Opretter en karakter med id, navn og det angivne inventar.
     */
    public Character(int id, String name, Inventory inventory) {
        this.id = id;
        this.name = name;
        this.inventory = inventory;
    }

    /**
     * Returnerer karakterens id.
     */
    public int getId() {
        return id;
    }

    /**
     * Returnerer karakterens tilknyttede inventar, som kan være null.
     */
    public Inventory getInventory() {
        return inventory;
    }

    /**
     * Returnerer karakterens navn.
     */
    public String getName() {
        return name;
    }


}
