package org.example.model.items;

public class Tool extends Item{

    public Tool(Integer id, String name, double weight, HandType handtype) {
        super(id, name, weight, Category.TOOLS, handtype);
    }

    public Tool(String name, double weight, HandType handType) {
        super(name, weight, Category.TOOLS, handType);
    }
}
