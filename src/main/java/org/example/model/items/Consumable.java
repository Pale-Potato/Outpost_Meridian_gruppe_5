package org.example.model.items;

import org.example.model.items.Category;
import org.example.model.items.HandType;

public class Consumable extends Item implements Stackable {

    public Consumable(int id, String name, double weight, HandType handType) {
        super(id, name, weight, Category.CONSUMABLES, handType);
    }

    @Override
    public boolean stackable() {
        return true;
    }
}
