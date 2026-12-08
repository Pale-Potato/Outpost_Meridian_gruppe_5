package org.example.model.items;

import java.math.BigDecimal;

public class SpecialItem extends Item{

    public SpecialItem(Integer id, String name, BigDecimal weight, HandType handtype) {
        super(id, name, weight, Category.SPECIALS, handtype);
    }

    public SpecialItem(String name, BigDecimal weight, HandType handType) {
        super(name, weight, Category.SPECIALS, handType);
    }
}
