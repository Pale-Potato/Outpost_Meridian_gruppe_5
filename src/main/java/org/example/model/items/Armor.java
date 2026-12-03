package org.example.model.items;

public class Armor extends Item {

    public Armor(Integer id, String name, double weight, Category category, HandType handtype) {
        super(id, name, weight, category, handtype);
    }

    public Armor(String name, double weight, Category category, HandType handType) {
        super(name, weight, category, handType);
    }
}
