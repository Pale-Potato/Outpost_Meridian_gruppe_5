package org.example.model.items;

public class SpecialItem extends Item{

    public SpecialItem(Integer id, String name, double weight, HandType handtype) {
        super(id, name, weight, Category.SPECIALS, handtype);
    }

    public SpecialItem(String name, double weight, HandType handType) {
        super(name, weight, Category.SPECIALS, handType);
    }
}
