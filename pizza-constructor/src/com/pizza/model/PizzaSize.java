package com.pizza.model;


 //Размер пиццы с количеством кусочков.

public enum PizzaSize {
    SMALL("Маленькая", 6),
    MEDIUM("Средняя", 8),
    LARGE("Большая", 12);

    private final String displayName;
    private final int slices;

    PizzaSize(String displayName, int slices) {
        this.displayName = displayName;
        this.slices = slices;
    }

    public String getDisplayName() { return displayName; }
    public int getSlices() { return slices; }

    @Override
    public String toString() {
        return String.format("%s (%d кусочков)", displayName, slices);
    }
}
