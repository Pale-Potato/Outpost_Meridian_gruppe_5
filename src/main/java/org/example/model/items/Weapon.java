package org.example.model.items;

import java.math.BigDecimal;

public class Weapon extends Item {

    private HandType handType;

    /**
     * Opretter et våben med det angivne id, navn, vægt og håndtype.
     */
    public Weapon(Integer id, String name, BigDecimal weight, HandType handtype) {
        super(id, name, weight, Category.WEAPONS, handtype);
    }

    /**
     * Opretter et våben uden database-id.
     */
    public Weapon(String name, BigDecimal weight, HandType handType) {
        super(name, weight, Category.WEAPONS, handType);
    }

}
