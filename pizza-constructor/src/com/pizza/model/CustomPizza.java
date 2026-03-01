package com.pizza.model;


 //Кастомная пицца — создаётся в заказе, не сохраняется в систему.
  //Наследует от Pizza, демонстрирует наследование.

public class CustomPizza extends Pizza {
    private boolean custom;
    public CustomPizza(String name, PizzaBase base) {
        super(name, base);
        this.custom = true;
    }

    public boolean isCustom() { return custom; }

    @Override
    public String toString() {
        return "[КАСТОМ] " + super.toString();
    }
}
