package com.pizza.model;


 //Ингредиент для пиццы.
 //Содержит название и стоимость.

public class Ingredient extends BaseEntity implements Comparable<Ingredient> {

    private String name;
    private double cost;

    public Ingredient(String name, double cost) {
        super();
        this.name = name;
        this.cost = cost;
    }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public double getCost() { return cost; }
    public void setCost(double cost) { this.cost = cost; }

    @Override
    public int compareTo(Ingredient other) {
        return this.name.compareToIgnoreCase(other.name);
    }

    @Override
    public String toString() {
        return String.format("%s (%.2f руб.) [%s]", name, cost, getId().toString().substring(0, 8));
    }
}
