package org.example.model.items;

public class Weapon extends Item {

    private HandType handType;

    public Weapon(Integer id, String name, double weight, Category category, HandType handtype, HandType handType) {
        super(id, name, weight, category, handtype);
        this.handType = handType;
    }

    public Weapon(String name, double weight, Category category, HandType handType, HandType handType1) {
        super(name, weight, category, handType);
        this.handType = handType1;
    }

    public HandType getHandtype() {
        return handType;
    }
}
