package org.example.model.items;

public class Weapon extends Item {

    private HandType handType;

    public Weapon(Integer id, String name, double weight, HandType handtype) {
        super(id, name, weight, Category.WEAPONS, handtype);
    }

    public Weapon(String name, double weight, HandType handType) {
        super(name, weight, Category.WEAPONS, handType);
    }

}
