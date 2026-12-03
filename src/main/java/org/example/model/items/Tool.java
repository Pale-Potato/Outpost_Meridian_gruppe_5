package org.example.model.items;

public class Tool extends Item{

    public Tool(Integer id, String name, double weight, Category category, HandType handtype) {
        super(id, name, weight, category, handtype);
    }

    public Tool(String name, double weight, Category category, HandType handType) {
        super(name, weight, category, handType);
    }
}
