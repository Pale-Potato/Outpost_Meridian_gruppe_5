package org.example.model.items;

public abstract interface Stackable {
    public default boolean stackable(){
        return true;
    };

    default int getMaxStackSize() {
        return 5;
    }
}
