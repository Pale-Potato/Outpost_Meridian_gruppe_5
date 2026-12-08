package org.example.model.items;

import java.math.BigDecimal;

public class Armor extends Item {

    public Armor(Integer id, String name, BigDecimal weight, HandType handtype) {
        super(id, name, weight, Category.ARMOR, handtype);
    }

    public Armor(String name, BigDecimal weight, HandType handType) {
        super(name, weight, Category.ARMOR, handType);
    }
}
