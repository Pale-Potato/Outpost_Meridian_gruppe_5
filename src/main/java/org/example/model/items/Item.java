package org.example.model.items;

public class Item {
    private Integer id;
    private String name;
    private double weight;
    private Category category;
    private HandType handType;
    private boolean stackable;

    public Item(Integer id, String name, double weight, Category category, HandType handtype, boolean stackable) {
        this.id = id;
        this.name = name;
        this.weight = weight;
        this.category = category;
        this.handType = handType;
        this.stackable = stackable;
    }

    public Item( String name, double weight, Category category, HandType handType, boolean stackable) {
        this(null, name, weight, category, handType, stackable);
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

    public int getCategoryID(){
        return 1;
    }

    public HandType getHandType() {
        return handType;
    }

    public int getHandtypeID(){
        return 1;
    }

    public boolean isStackable() {
        return stackable;
    }
}
