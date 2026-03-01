package com.pizza.model;

public class Guest extends BaseEntity implements Comparable<Guest> {
    private String name;

    public Guest(String name) {
        super();
        this.name = name;
    }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    @Override
    public int compareTo(Guest other) {
        return this.name.compareToIgnoreCase(other.name);
    }

    @Override
    public String toString() {
        return String.format("%s [%s]", name, getId().toString().substring(0, 8));
    }
}
