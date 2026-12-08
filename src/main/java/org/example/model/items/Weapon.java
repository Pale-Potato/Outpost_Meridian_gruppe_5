package org.example.model.items;

import java.math.BigDecimal;

public class Weapon extends Item {

    private HandType handType;

    public Weapon(Integer id, String name, BigDecimal weight, HandType handtype) {
        super(id, name, weight, Category.WEAPONS, handtype);
    }

    public Weapon(String name, BigDecimal weight, HandType handType) {
        super(name, weight, Category.WEAPONS, handType);
    }

}
