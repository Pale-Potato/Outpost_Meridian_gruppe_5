package org.example.model.items;

public class Item {
    private Integer id;
    private String name;
    private double weight;
    private Category category;
    private HandType handType;

    public Item(Integer id, String name, double weight, Category category, HandType handType) {
        this.id = id;
        this.name = name;
        this.weight = weight;
        this.category = category;
        this.handType = handType;
    }

    public Item( String name, double weight, Category category, HandType handType) {
        this(null, name, weight, category, handType);
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public double getWeight() {
        return weight;
    }

    public Category getCategory() {
        return category;
    }

    public HandType getHandType() {
        return handType;
    }

}
