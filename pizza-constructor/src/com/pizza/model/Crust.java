package com.pizza.model;

import java.util.ArrayList;
import java.util.List;


 //Бортик пиццы — делается из ингредиентов (кунжут, сыр и т.д.).
 //Каждый бортик имеет белый список (allowlist) ИЛИ чёрный список (blocklist) совместимых пицц.

public class Crust extends BaseEntity implements Comparable<Crust> {
    /** Название бортика */
    private String name;
    /** Ингредиент бортика */
    private Ingredient ingredient;
    /** Использовать белый список (true) или чёрный список (false) */
    private boolean useAllowList;
    /** Список ID пицц (белый или чёрный) */
    private List<String> pizzaIdList;

    public Crust(String name, Ingredient ingredient, boolean useAllowList) {
        super();
        this.name = name;
        this.ingredient = ingredient;
        this.useAllowList = useAllowList;
        this.pizzaIdList = new ArrayList<>();
    }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public Ingredient getIngredient() { return ingredient; }
    public void setIngredient(Ingredient ingredient) { this.ingredient = ingredient; }
    public boolean isUseAllowList() { return useAllowList; }
    public void setUseAllowList(boolean useAllowList) { this.useAllowList = useAllowList; }
    public List<String> getPizzaIdList() { return pizzaIdList; }

    /** Стоимость бортика = стоимость ингредиента */
    public double getCost() {
        return ingredient.getCost();
    }

    /**
     * Проверить совместимость бортика с пиццей.
     * Если useAllowList=true — пицца должна быть в списке.
     * Если useAllowList=false — пицца НЕ должна быть в списке.
     */
    public boolean isCompatibleWith(Pizza pizza) {
        String pizzaId = pizza.getId().toString();
        if (useAllowList) {
            return pizzaIdList.contains(pizzaId);
        } else {
            return !pizzaIdList.contains(pizzaId);
        }
    }

    /** Добавить пиццу в список */
    public void addPizzaToList(Pizza pizza) {
        String id = pizza.getId().toString();
        if (!pizzaIdList.contains(id)) {
            pizzaIdList.add(id);
        }
    }

    /** Удалить пиццу из списка */
    public void removePizzaFromList(Pizza pizza) {
        pizzaIdList.remove(pizza.getId().toString());
    }

    @Override
    public int compareTo(Crust other) {
        return this.name.compareToIgnoreCase(other.name);
    }

    @Override
    public String toString() {
        String listType = useAllowList ? "белый список" : "чёрный список";
        return String.format("%s (ингредиент: %s, %.2f руб., %s, %d пицц) [%s]",
                name, ingredient.getName(), getCost(), listType, pizzaIdList.size(),
                getId().toString().substring(0, 8));
    }
}
