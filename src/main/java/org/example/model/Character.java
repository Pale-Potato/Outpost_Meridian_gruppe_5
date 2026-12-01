package org.example.model;

public class Character {
    private int id;
    private String name;
    private Inventory inventory;

    public Character(int id, String name, Inventory inventory) {
        this.id = id;
        this.name = name;
        this.inventory = inventory;
    }


}
