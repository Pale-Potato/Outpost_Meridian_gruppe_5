package org.example.model.items;

import java.math.BigDecimal;

public class Tool extends Item{

    public Tool(Integer id, String name, BigDecimal weight, HandType handtype) {
        super(id, name, weight, Category.TOOLS, handtype);
    }

    public Tool(String name, BigDecimal weight, HandType handType) {
        super(name, weight, Category.TOOLS, handType);
    }
}
