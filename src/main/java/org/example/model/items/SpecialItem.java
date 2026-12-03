package org.example.model.items;

public class SpecialItem extends Item{

    public SpecialItem(Integer id, String name, double weight, Category category, HandType handtype) {
        super(id, name, weight, category, handtype);
    }

    public SpecialItem(String name, double weight, Category category, HandType handType) {
        super(name, weight, category, handType);
    }
}
