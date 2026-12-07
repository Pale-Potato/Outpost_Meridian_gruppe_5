package org.example.model.items;

public class Armor extends Item {

    public Armor(Integer id, String name, double weight, HandType handtype) {
        super(id, name, weight, Category.ARMOR, handtype);
    }

    public Armor(String name, double weight, HandType handType) {
        super(name, weight, Category.ARMOR, handType);
    }
}
