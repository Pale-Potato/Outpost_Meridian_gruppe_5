package org.example.model.items;

import java.math.BigDecimal;

public class Tool extends Item{

    /**
     * Opretter et værktøj med det angivne id, navn, vægt og håndtype.
     */
    public Tool(Integer id, String name, BigDecimal weight, HandType handtype) {
        super(id, name, weight, Category.TOOLS, handtype);
    }

    /**
     * Opretter et værktøj uden database-id.
     */
    public Tool(String name, BigDecimal weight, HandType handType) {
        super(name, weight, Category.TOOLS, handType);
    }
}
