package org.example.service;

import org.example.model.items.HandType;
import org.example.model.items.Category;
import org.example.model.items.Item;

public class EquipmentService {
    private Item PRIMARY;
    private Item OFF_HAND;

    /**
     * Kontrollerer, at genstanden er et våben, før det udstyres.
     * Reglerne for de enkelte hænder genbruges fra equipItem.
     */
    public void equipWeapon(Item item) {
        if (item == null || item.getCategory() != Category.WEAPONS) {
            throw new IllegalArgumentException("This item is not a weapon.");
        }
        equipItem(item);
    }

    /**
     * Fjerner genstanden fra de hænder, hvor den er udstyret.
     * Begge hænder ryddes, hvis genstanden er et tohåndsvåben.
     */
    public void unequipItem(int itemID) {
        if (PRIMARY != null && PRIMARY.getId() == itemID) {
            PRIMARY = null;
        }
        if (OFF_HAND != null && OFF_HAND.getId() == itemID) {
            OFF_HAND = null;
        }
    }

    /**
     * Udstyrer genstanden i de angivne hænder og erstatter udstyr, der er i vejen.
     * Tohåndsudstyr optager begge hænder.
     */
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
            default -> throw new IllegalArgumentException("Dette item kan ikke udstyres i hænderne");
        }
    }

    /**
     * Returnerer genstanden i den primære hånd eller null, hvis hånden er tom.
     */
    public Item getPrimaryHand() {
        return PRIMARY;
    }

    /**
     * Returnerer genstanden i den sekundære hånd eller null, hvis hånden er tom.
     */
    public Item getOffHand() {
        return OFF_HAND;
    }
}
