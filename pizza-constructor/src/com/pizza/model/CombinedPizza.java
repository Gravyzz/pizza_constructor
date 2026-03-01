package com.pizza.model;


 //Комбинированная пицца — половина одной + половина другой.
 //Общая основа, но бортики могут быть разными.

public class CombinedPizza extends Pizza {
    private Pizza firstHalf;
    private Pizza secondHalf;
    private Crust firstCrust;
    private Crust secondCrust;

    public CombinedPizza(String name, PizzaBase sharedBase, Pizza firstHalf, Pizza secondHalf) {
        super(name, sharedBase);
        this.firstHalf = firstHalf;
        this.secondHalf = secondHalf;
    }

    public Pizza getFirstHalf() { return firstHalf; }
    public void setFirstHalf(Pizza firstHalf) { this.firstHalf = firstHalf; }
    public Pizza getSecondHalf() { return secondHalf; }
    public void setSecondHalf(Pizza secondHalf) { this.secondHalf = secondHalf; }
    public Crust getFirstCrust() { return firstCrust; }
    public void setFirstCrust(Crust firstCrust) { this.firstCrust = firstCrust; }
    public Crust getSecondCrust() { return secondCrust; }
    public void setSecondCrust(Crust secondCrust) { this.secondCrust = secondCrust; }


     //Полиморфный расчёт стоимости комбинированной пиццы.
     //Стоимость = основа + половина ингредиентов каждой пиццы + бортики.

    @Override
    public double calculateCost() {
        double cost = getBase().getCost();
        // Половина стоимости ингредиентов каждой пиццы
        double firstIngCost = firstHalf.getIngredients().stream().mapToDouble(Ingredient::getCost).sum();
        double secondIngCost = secondHalf.getIngredients().stream().mapToDouble(Ingredient::getCost).sum();
        cost += (firstIngCost / 2.0) + (secondIngCost / 2.0);
        // Стоимость бортиков
        if (firstCrust != null) cost += firstCrust.getCost();
        if (secondCrust != null) cost += secondCrust.getCost();
        return cost;
    }

    @Override
    public String toString() {
        return String.format("[КОМБО] %s + %s (%.2f руб.) [%s]",
                firstHalf.getName(), secondHalf.getName(), calculateCost(),
                getId().toString().substring(0, 8));
    }
}
