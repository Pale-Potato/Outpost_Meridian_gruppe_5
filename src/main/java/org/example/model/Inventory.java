package org.example.model;

import org.example.model.items.Item;

import java.math.BigDecimal;
import java.util.List;

public class Inventory {
    private List<Item> items;
    private int maxSlots;
    private BigDecimal maxWeight;
    private int unlockedSlots;

    /**
     * Opretter et inventar med genstande, vægtgrænse og grænser for pladser.
     */
    public Inventory(List<Item> items, int maxSlots, BigDecimal maxWeight, int unlockedSlots) {
        this.items = items;
        this.maxSlots = maxSlots;
        this.maxWeight = maxWeight;
        this.unlockedSlots = unlockedSlots;
    }

    /**
     * Returnerer listen over genstande i inventaret.
     */
    public List<Item> getItems() {
        return items;
    }

    /**
     * Returnerer det maksimale antal pladser, inventaret kan få.
     */
    public int getMaxSlots() {
        return maxSlots;
    }

    /**
     * Returnerer inventarets maksimalt tilladte vægt.
     */
    public BigDecimal getMaxWeight() {
        return maxWeight;
    }

    /**
     * Returnerer antallet af pladser, der er låst op.
     */
    public int getUnlockedSlots() {
        return unlockedSlots;
    }
}
