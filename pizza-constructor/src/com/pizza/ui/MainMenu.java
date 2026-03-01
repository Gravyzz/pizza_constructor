package com.pizza.ui;

import com.pizza.util.ConsoleHelper;


 // Главное меню приложения.

public class MainMenu {
    private final IngredientMenu ingredientMenu;
    private final PizzaBaseMenu pizzaBaseMenu;
    private final PizzaMenu pizzaMenu;
    private final CrustMenu crustMenu;
    private final OrderMenu orderMenu;

    public MainMenu(IngredientMenu ingredientMenu, PizzaBaseMenu pizzaBaseMenu,
                    PizzaMenu pizzaMenu, CrustMenu crustMenu, OrderMenu orderMenu) {
        this.ingredientMenu = ingredientMenu;
        this.pizzaBaseMenu = pizzaBaseMenu;
        this.pizzaMenu = pizzaMenu;
        this.crustMenu = crustMenu;
        this.orderMenu = orderMenu;
    }


    public void run() {
        while (true) {
            ConsoleHelper.printHeader(" КОНСТРУКТОР ПИЦЦЫ — ГЛАВНОЕ МЕНЮ");
            System.out.println("  1. Управление ингредиентами");
            System.out.println("  2. Управление основами (тестом)");
            System.out.println("  3. Управление пиццами");
            System.out.println("  4. Управление бортиками");
            System.out.println("  5. Управление заказами");
            System.out.println("  0. Выход");
            ConsoleHelper.printSeparator();

            int choice = ConsoleHelper.readInt("Выберите пункт: ");

            switch (choice) {
                case 1: ingredientMenu.show(); break;
                case 2: pizzaBaseMenu.show(); break;
                case 3: pizzaMenu.show(); break;
                case 4: crustMenu.show(); break;
                case 5: orderMenu.show(); break;
                case 0:
                    System.out.println("До свидания! ");
                    return;
                default:
                    System.out.println("  ⚠ Неверный пункт меню!");
            }
        }
    }
}
