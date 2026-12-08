package org.example.model;

import org.example.model.items.Item;

import java.math.BigDecimal;
import java.util.List;

public class Inventory {
    private List<Item> items;
    private int maxSlots;
    private BigDecimal maxWeight;
    private int unlockedSlots;

    public Inventory(List<Item> items, int maxSlots, BigDecimal maxWeight, int unlockedSlots) {
        this.items = items;
        this.maxSlots = maxSlots;
        this.maxWeight = maxWeight;
        this.unlockedSlots = unlockedSlots;
    }

    public List<Item> getItems() {
        return items;
    }

    public int getMaxSlots() {
        return maxSlots;
    }

    public BigDecimal getMaxWeight() {
        return maxWeight;
    }

    public int getUnlockedSlots() {
        return unlockedSlots;
    }
}
