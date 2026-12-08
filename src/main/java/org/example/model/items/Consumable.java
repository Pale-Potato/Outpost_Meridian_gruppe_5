package org.example.model.items;

import org.example.model.items.Category;
import org.example.model.items.HandType;

import java.math.BigDecimal;

public class Consumable extends Item implements Stackable {

    public Consumable(int id, String name, BigDecimal weight, HandType handType) {
        super(id, name, weight, Category.CONSUMABLES, handType);
    }

    @Override
    public boolean stackable() {
        return true;
    }
}
