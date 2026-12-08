package org.example.service;

import org.example.model.items.HandType;
import org.example.model.items.Item;

public class EquipmentService {
    private Item PRIMARY;
    private Item OFF_HAND;

    public void equipItem(Item item) {
        if (item == null || item.getHandType() == null) {
            throw new IllegalArgumentException("Item and HandType must have a value");
        }

        switch (item.getHandType()) {
            case PRIMARY -> {
                // Hvis vi har et two-handed våben i forvejen, ryd begge hænder først
                if (PRIMARY != null && PRIMARY.getHandType() == HandType.TWO_HANDED) {
                    OFF_HAND = null;
                }
                PRIMARY = item;
            }
            case OFF_HAND -> {
                // Hvis vi har et two-handed våben, kan man ikke tage noget i offhand uden at fjerne det
                if (PRIMARY != null && PRIMARY.getHandType() == HandType.TWO_HANDED) {
                    PRIMARY = null;
                }
                OFF_HAND = item;
            }
            case TWO_HANDED -> {
                // Two-handed optager begge hænder, så både primaryHand og offHand opdateres
                PRIMARY = item;
                OFF_HAND = item; // Eller sæt offHand = null, alt efter hvordan du viser det i UI
            }
            default -> throw new IllegalArgumentException("This item cannot be equipped in your hands.");
        }
    }

    public Item getPrimaryHand() {
        return PRIMARY;
    }

    public Item getOffHand() {
        return OFF_HAND;
    }
}
