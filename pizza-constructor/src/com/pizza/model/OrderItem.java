package com.pizza.model;

import java.util.ArrayList;
import java.util.List;


 //Элемент заказа — пицца определённого размера с настройками кусочков, бортиком и списком гостей для разделения счёта.


public class OrderItem extends BaseEntity {
    private Pizza pizza;

    private PizzaSize size;

    private List<Slice> slices;

    private Crust crust;

    private List<Guest> guests;

    private List<Ingredient> doubledIngredients;

    public OrderItem(Pizza pizza, PizzaSize size) {
        super();
        this.pizza = pizza;
        this.size = size;
        this.guests = new ArrayList<>();
        this.doubledIngredients = new ArrayList<>();
        // Создаём кусочки по размеру
        this.slices = new ArrayList<>();
        for (int i = 1; i <= size.getSlices(); i++) {
            slices.add(new Slice(i));
        }
    }

    public Pizza getPizza() { return pizza; }
    public void setPizza(Pizza pizza) { this.pizza = pizza; }
    public PizzaSize getSize() { return size; }
    public List<Slice> getSlices() { return slices; }
    public Crust getCrust() { return crust; }
    public void setCrust(Crust crust) { this.crust = crust; }
    public List<Guest> getGuests() { return guests; }
    public List<Ingredient> getDoubledIngredients() { return doubledIngredients; }


    public void addGuest(Guest guest) {
        if (!guests.contains(guest)) guests.add(guest);
    }

    public void doubleIngredient(Ingredient ingredient) {
        if (!doubledIngredients.contains(ingredient)) doubledIngredients.add(ingredient);
    }

    public void addIngredientToSliceRange(Ingredient ingredient, int startSlice, int endSlice) {
        for (Slice slice : slices) {
            if (slice.getNumber() >= startSlice && slice.getNumber() <= endSlice) {
                slice.addIngredient(ingredient);
            }
        }
    }

    public double calculateCost() {
        double cost = pizza.calculateCost();
        for (Ingredient ing : doubledIngredients) {
            cost += ing.getCost();
        }
        if (crust != null) {
            cost += crust.getCost();
        }

        for (Slice slice : slices) {
            cost += slice.getExtraCost();
        }
        return cost;
    }

    public List<Double> splitCostAmongGuests() {
        List<Double> shares = new ArrayList<>();
        if (guests.isEmpty()) {
            shares.add(calculateCost());
            return shares;
        }
        double totalCost = calculateCost();
        int guestCount = guests.size();
        // Округляем до 2 знаков вниз
        double sharePerGuest = Math.floor(totalCost / guestCount * 100) / 100.0;
        double remainder = Math.round((totalCost - sharePerGuest * guestCount) * 100) / 100.0;

        for (int i = 0; i < guestCount; i++) {
            if (i == 0) {
                shares.add(Math.round((sharePerGuest + remainder) * 100) / 100.0);
            } else {
                shares.add(sharePerGuest);
            }
        }
        return shares;
    }

    @Override
    public String toString() {
        String crustStr = crust != null ? ", бортик: " + crust.getName() : "";
        return String.format("%s [%s%s] — %.2f руб.",
                pizza.getName(), size.getDisplayName(), crustStr, calculateCost());
    }
}
