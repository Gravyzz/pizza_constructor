package com.pizza;

import com.pizza.model.*;
import com.pizza.service.*;
import com.pizza.ui.*;


public class Main {
    public static void main(String[] args) {

        System.out.println("    КОНСТРУКТОР ПИЦЦЫ       ");


        //  Создание репозиториев (generic)
        Repository<Ingredient> ingredientRepo = new InMemoryRepository<>();
        Repository<PizzaBase> baseRepo = new InMemoryRepository<>();
        Repository<Pizza> pizzaRepo = new InMemoryRepository<>();
        Repository<Crust> crustRepo = new InMemoryRepository<>();
        Repository<Order> orderRepo = new InMemoryRepository<>();

        // Сервис для основ с бизнес-правилами*
        PizzaBaseService baseService = new PizzaBaseService(baseRepo);

        // Предзагрузка тестовых данных
        loadSampleData(ingredientRepo, baseService, pizzaRepo, crustRepo);

        // Создание меню
        IngredientMenu ingredientMenu = new IngredientMenu(ingredientRepo);
        PizzaBaseMenu pizzaBaseMenu = new PizzaBaseMenu(baseService);
        PizzaMenu pizzaMenu = new PizzaMenu(pizzaRepo, ingredientRepo, baseRepo);
        CrustMenu crustMenu = new CrustMenu(crustRepo, ingredientRepo, pizzaRepo);
        OrderMenu orderMenu = new OrderMenu(orderRepo, pizzaRepo, ingredientRepo, baseRepo, crustRepo);

        MainMenu mainMenu = new MainMenu(ingredientMenu, pizzaBaseMenu, pizzaMenu, crustMenu, orderMenu);

        //  Запуск
        mainMenu.run();
    }


    private static void loadSampleData(Repository<Ingredient> ingredientRepo,
                                        PizzaBaseService baseService,
                                        Repository<Pizza> pizzaRepo,
                                        Repository<Crust> crustRepo) {
        // Ингредиенты
        Ingredient tomato = new Ingredient("Помидор", 30.0);
        Ingredient cheese = new Ingredient("Моцарелла", 80.0);
        Ingredient pepperoni = new Ingredient("Пепперони", 100.0);
        Ingredient mushrooms = new Ingredient("Грибы", 50.0);
        Ingredient olives = new Ingredient("Оливки", 40.0);
        Ingredient ham = new Ingredient("Ветчина", 90.0);
        Ingredient basil = new Ingredient("Базилик", 20.0);
        Ingredient sesame = new Ingredient("Кунжут", 15.0);
        Ingredient pineapple = new Ingredient("Ананас", 60.0);

        ingredientRepo.add(tomato);
        ingredientRepo.add(cheese);
        ingredientRepo.add(pepperoni);
        ingredientRepo.add(mushrooms);
        ingredientRepo.add(olives);
        ingredientRepo.add(ham);
        ingredientRepo.add(basil);
        ingredientRepo.add(sesame);
        ingredientRepo.add(pineapple);

        // Основы
        PizzaBase classic = new PizzaBase("Классическое", 150.0, true);
        PizzaBase black = new PizzaBase("Чёрное", 30.0, false);   // 20% от 150 = 30
        PizzaBase thick = new PizzaBase("Толстое", 25.0, false);

        baseService.addBase(classic);
        baseService.addBase(black);
        baseService.addBase(thick);

        // Пиццы
        Pizza margherita = new Pizza("Маргарита", classic);
        margherita.addIngredient(tomato);
        margherita.addIngredient(cheese);
        margherita.addIngredient(basil);
        pizzaRepo.add(margherita);

        Pizza pepperoniPizza = new Pizza("Пепперони", classic);
        pepperoniPizza.addIngredient(tomato);
        pepperoniPizza.addIngredient(cheese);
        pepperoniPizza.addIngredient(pepperoni);
        pizzaRepo.add(pepperoniPizza);

        Pizza hawaiian = new Pizza("Гавайская", classic);
        hawaiian.addIngredient(tomato);
        hawaiian.addIngredient(cheese);
        hawaiian.addIngredient(ham);
        hawaiian.addIngredient(pineapple);
        pizzaRepo.add(hawaiian);

        Pizza funghi = new Pizza("Грибная", black);
        funghi.addIngredient(cheese);
        funghi.addIngredient(mushrooms);
        funghi.addIngredient(olives);
        pizzaRepo.add(funghi);

        // Бортики
        Crust sesameCrust = new Crust("Кунжутный", sesame, false); // чёрный список — совместим со всеми кроме указанных
        crustRepo.add(sesameCrust);

        Crust cheeseCrust = new Crust("Сырный", cheese, false);
        crustRepo.add(cheeseCrust);

        System.out.println("   Загружены тестовые данные (9 ингредиентов, 3 основы, 4 пиццы, 2 бортика)");
        System.out.println();
    }
}
