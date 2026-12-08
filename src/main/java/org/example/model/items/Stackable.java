package org.example.model.items;

import java.util.ArrayList;
import java.util.List;

public interface Stackable {
    boolean stackable();

    default int getMaxStackSize() {
        return 5;
    }

    default List<Integer> calculateStacks(int quantity) {
        List<Integer> stacks = new ArrayList<>();
        if (quantity <= 0) return stacks;

        if (!stackable()) {
            for (int i = 0; i < quantity; i++) stacks.add(1);
            return stacks;
        }

        int remaining = quantity;
        while (remaining > 0) {
            int currentStack = Math.min(remaining, getMaxStackSize());
            stacks.add(currentStack);
            remaining -= currentStack;
        }
        return stacks;
    }
}