package org.example.model.items;

import org.example.model.items.Category;
import org.example.model.items.HandType;

import java.math.BigDecimal;

public class Consumable extends Item implements Stackable {

    /**
     * Opretter en forbrugsgenstand med det angivne id, navn, vægt og håndtype.
     */
    public Consumable(int id, String name, BigDecimal weight, HandType handType) {
        super(id, name, weight, Category.CONSUMABLES, handType);
    }

    /**
     * Returnerer true, fordi genstanden kan stables.
     */
    @Override
    public boolean stackable() {
        return true;
    }
}
