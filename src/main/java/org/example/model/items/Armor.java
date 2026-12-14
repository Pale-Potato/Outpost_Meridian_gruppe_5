package org.example.model.items;

import java.math.BigDecimal;

public class Armor extends Item {

    /**
     * Opretter en rustning med det angivne id, navn, vægt og håndtype.
     */
    public Armor(Integer id, String name, BigDecimal weight, HandType handtype) {
        super(id, name, weight, Category.ARMOR, handtype);
    }

    /**
     * Opretter en rustning uden database-id.
     */
    public Armor(String name, BigDecimal weight, HandType handType) {
        super(name, weight, Category.ARMOR, handType);
    }
}
