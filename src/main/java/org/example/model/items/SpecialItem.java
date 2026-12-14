package org.example.model.items;

import java.math.BigDecimal;

public class SpecialItem extends Item{

    /**
     * Opretter en specialgenstand med det angivne id, navn, vægt og håndtype.
     */
    public SpecialItem(Integer id, String name, BigDecimal weight, HandType handtype) {
        super(id, name, weight, Category.SPECIALS, handtype);
    }

    /**
     * Opretter en specialgenstand uden database-id.
     */
    public SpecialItem(String name, BigDecimal weight, HandType handType) {
        super(name, weight, Category.SPECIALS, handType);
    }
}
