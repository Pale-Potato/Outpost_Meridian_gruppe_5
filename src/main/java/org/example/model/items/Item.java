package org.example.model.items;

public abstract class Item {
    private int id;
    private String name;
    private double weight;
    private Category category;

    public Item(int id, String name, double weight, Category category) {
        this.id = id;
        this.name = name;
        this.weight = weight;
        this.category = category;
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

    public Category getCatagory() {
        return category;
    }
}
