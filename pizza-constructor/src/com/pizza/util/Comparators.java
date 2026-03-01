package com.pizza.util;

import com.pizza.model.*;

import java.util.Comparator;


 //Класс с компараторами для сортировки сущностей.

public class Comparators {


    public static final Comparator<Ingredient> INGREDIENT_BY_COST =
            Comparator.comparingDouble(Ingredient::getCost);

    // Сортировка ингредиентов по имени
    public static final Comparator<Ingredient> INGREDIENT_BY_NAME =
            Comparator.comparing(Ingredient::getName, String.CASE_INSENSITIVE_ORDER);

    // Сортировка пицц по стоимости
    public static final Comparator<Pizza> PIZZA_BY_COST =
            Comparator.comparingDouble(Pizza::calculateCost);

    // Сортировка пицц по имени
    public static final Comparator<Pizza> PIZZA_BY_NAME =
            Comparator.comparing(Pizza::getName, String.CASE_INSENSITIVE_ORDER);

    // Сортировка заказов по номеру
    public static final Comparator<Order> ORDER_BY_NUMBER =
            Comparator.comparingInt(Order::getOrderNumber);

    // Сортировка заказов по стоимости
    public static final Comparator<Order> ORDER_BY_COST =
            Comparator.comparingDouble(Order::calculateTotalCost);

    // Сортировка заказов по дате
    public static final Comparator<Order> ORDER_BY_DATE =
            Comparator.comparing(Order::getOrderTime);

    // Сортировка основ по стоимости
    public static final Comparator<PizzaBase> BASE_BY_COST =
            Comparator.comparingDouble(PizzaBase::getCost);

    // Сортировка бортиков по имени
    public static final Comparator<Crust> CRUST_BY_NAME =
            Comparator.comparing(Crust::getName, String.CASE_INSENSITIVE_ORDER);
}
