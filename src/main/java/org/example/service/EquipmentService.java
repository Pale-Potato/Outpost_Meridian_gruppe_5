package org.example.service;

import org.example.model.items.HandType;
import org.example.model.items.Item;

public class EquipmentService {
    private Item primaryHand;
    private Item offHand;

    public void equipItem(Item item) {
        if (item == null || item.getHandType() == null) {
            throw new IllegalArgumentException("Item and HandType must have a value");
        }

        switch (item.getHandType()) {
            case PRIMARY -> {
                // Hvis vi har et two-handed våben i forvejen, ryd begge hænder først
                if (primaryHand != null && primaryHand.getHandType() == HandType.TWO_HANDED) {
                    offHand = null;
                }
                primaryHand = item;
            }
            case OFF_HAND -> {
                // Hvis vi har et two-handed våben, kan man ikke tage noget i offhand uden at fjerne det
                if (primaryHand != null && primaryHand.getHandType() == HandType.TWO_HANDED) {
                    primaryHand = null;
                }
                offHand = item;
            }
            case TWO_HANDED -> {
                // Two-handed optager begge hænder
                primaryHand = item;
                offHand = item;
            }
            default -> throw new IllegalArgumentException("Dette item kan ikke udstyres i hænderne");
        }
    }

    // Kaldes når et item fjernes fra inventory, så spilleren ikke har et "spøgelsesvåben" udstyret
    public void unequipItemById(int itemId) {
        if (primaryHand != null && primaryHand.getId() == itemId) {
            primaryHand = null;
        }
        if (offHand != null && offHand.getId() == itemId) {
            offHand = null;
        }
    }

    public Item getPrimaryHand() {
        return primaryHand;
    }

    public Item getOffHand() {
        return offHand;
    }
}
