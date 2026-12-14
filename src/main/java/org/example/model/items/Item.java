package org.example.model.items;

import java.math.BigDecimal;

public class Item {
    private Integer id;
    private String name;
    private BigDecimal weight;
    private Category category;
    private HandType handType;

    /**
     * Opretter en genstand med det angivne id, navn, vægt og håndtype.
     */
    public Item(Integer id, String name, BigDecimal weight, Category category, HandType handType) {
        this.id = id;
        this.name = name;
        this.weight = weight;
        this.category = category;
        this.handType = handType;
    }

    /**
     * Opretter en genstand uden database-id.
     */
    public Item( String name, BigDecimal weight, Category category, HandType handType) {
        this(null, name, weight, category, handType);
    }

    /**
     * Returnerer genstandens id.
     */
    public int getId() {
        return id;
    }

    /**
     * Returnerer genstandens navn.
     */
    public String getName() {
        return name;
    }

    /**
     * Returnerer vægten af ét eksemplar.
     */
    public BigDecimal getWeight() {
        return weight;
    }

    /**
     * Returnerer den kategori, genstanden tilhører.
     */
    public Category getCategory() {
        return category;
    }

    /**
     * Returnerer, hvilken hånd eller hvilke hænder genstanden bruger.
     */
    public HandType getHandType() {
        return handType;
    }

}
