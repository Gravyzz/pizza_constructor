package com.pizza.model;

import java.util.ArrayList;
import java.util.List;


 //Кусочек пиццы с индивидуальной настройкой ингредиентов.

public class Slice {
    private final int number;
    private List<Ingredient> extraIngredients;

    public Slice(int number) {
        this.number = number;
        this.extraIngredients = new ArrayList<>();
    }

    public int getNumber() { return number; }
    public List<Ingredient> getExtraIngredients() { return extraIngredients; }

    public void addIngredient(Ingredient ingredient) {
        extraIngredients.add(ingredient);
    }

    public void removeIngredient(Ingredient ingredient) {
        extraIngredients.remove(ingredient);
    }

    public double getExtraCost() {
        return extraIngredients.stream().mapToDouble(Ingredient::getCost).sum();
    }

    @Override
    public String toString() {
        if (extraIngredients.isEmpty()) {
            return String.format("  Кусочек %d: стандартный", number);
        }
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("  Кусочек %d: +", number));
        for (int i = 0; i < extraIngredients.size(); i++) {
            if (i > 0) sb.append(", ");
            sb.append(extraIngredients.get(i).getName());
        }
        return sb.toString();
    }
}
