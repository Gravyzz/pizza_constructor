package com.pizza.model;

import java.util.ArrayList;
import java.util.List;


 //Пицца — основная сущность.
 //Содержит название, список ингредиентов и основу.
 // Стоимость = сумма ингредиентов + стоимость основы. Не может существовать без основы.

public class Pizza extends BaseEntity implements Comparable<Pizza> {
    private String name;
    private List<Ingredient> ingredients;
    private PizzaBase base;

    public Pizza(String name, PizzaBase base) {
        super();
        if (base == null) {
            throw new IllegalArgumentException("Пицца не может существовать без основы!");
        }
        this.name = name;
        this.base = base;
        this.ingredients = new ArrayList<>();
    }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public List<Ingredient> getIngredients() { return ingredients; }
    public void setIngredients(List<Ingredient> ingredients) { this.ingredients = ingredients; }
    public PizzaBase getBase() { return base; }
    public void setBase(PizzaBase base) {
        if (base == null) throw new IllegalArgumentException("Пицца не может существовать без основы!");
        this.base = base;
    }


    public void addIngredient(Ingredient ingredient) {
        ingredients.add(ingredient);
    }

    public void removeIngredient(Ingredient ingredient) {
        ingredients.remove(ingredient);
    }


    public double calculateCost() {
        double ingredientCost = ingredients.stream().mapToDouble(Ingredient::getCost).sum();
        return ingredientCost + base.getCost();
    }

    @Override
    public int compareTo(Pizza other) {
        return this.name.compareToIgnoreCase(other.name);
    }

    @Override
    public String toString() {
        return String.format("%s (%.2f руб., основа: %s) [%s]",
                name, calculateCost(), base.getTypeName(), getId().toString().substring(0, 8));
    }
}
