package org.example.model;

import org.example.model.items.Item;

import java.util.List;

public class Inventory {
    private List<Item> items;
    private int maxSlots;
    private double maxWeight;
    private int unlockedSlots;

    public Inventory(List<Item> items, int maxSlots, double maxWeight, int unlockedSlots) {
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

    public double getMaxWeight() {
        return maxWeight;
    }

    public int getUnlockedSlots() {
        return unlockedSlots;
    }
}
