package com.pizza.ui;

import com.pizza.model.*;
import com.pizza.service.Repository;
import com.pizza.util.ConsoleHelper;
import com.pizza.util.Comparators;
import com.pizza.util.FilterService;

import java.util.Collections;
import java.util.List;


 // Меню управления пиццами (CRUD + фильтрация).

public class PizzaMenu {
    private final Repository<Pizza> pizzaRepo;
    private final Repository<Ingredient> ingredientRepo;
    private final Repository<PizzaBase> baseRepo;
    private final FilterService<Pizza> filterService = new FilterService<>();

    public PizzaMenu(Repository<Pizza> pizzaRepo, Repository<Ingredient> ingredientRepo,
                     Repository<PizzaBase> baseRepo) {
        this.pizzaRepo = pizzaRepo;
        this.ingredientRepo = ingredientRepo;
        this.baseRepo = baseRepo;
    }

    public void show() {
        while (true) {
            ConsoleHelper.printHeader("ПИЦЦЫ");
            System.out.println("  1. Список всех пицц");
            System.out.println("  2. Создать пиццу");
            System.out.println("  3. Редактировать пиццу");
            System.out.println("  4. Удалить пиццу");
            System.out.println("  5. Подробности пиццы");
            System.out.println("  6. Поиск по названию");
            System.out.println("  7. Фильтр по ингредиенту");
            System.out.println("  8. Сортировать по стоимости");
            System.out.println("  9. Сортировать по названию");
            System.out.println("  0. Назад");

            int choice = ConsoleHelper.readInt("Выберите: ");
            switch (choice) {
                case 1: listAll(); break;
                case 2: create(); break;
                case 3: edit(); break;
                case 4: delete(); break;
                case 5: details(); break;
                case 6: searchByName(); break;
                case 7: filterByIngredient(); break;
                case 8: sortByCost(); break;
                case 9: sortByName(); break;
                case 0: return;
                default: System.out.println("  Неверный пункт!");
            }
        }
    }

    private void listAll() {
        List<Pizza> all = pizzaRepo.getAll();
        if (all.isEmpty()) { System.out.println("  Пицц нет."); return; }
        for (int i = 0; i < all.size(); i++) {
            System.out.printf("  %d. %s%n", i + 1, all.get(i));
        }
    }

    private void create() {
        if (baseRepo.getAll().isEmpty()) {
            System.out.println("  ⚠ Сначала создайте хотя бы одну основу!");
            return;
        }
        String name = ConsoleHelper.readLine("Название пиццы: ");

        System.out.println("  Выберите основу:");
        PizzaBase base = ConsoleHelper.selectFromList(baseRepo.getAll(), "Номер основы: ");
        if (base == null) return;

        Pizza pizza = new Pizza(name, base);

        // Добавление ингредиентов
        if (!ingredientRepo.getAll().isEmpty()) {
            System.out.println("  Добавьте ингредиенты (0 — завершить):");
            while (true) {
                List<Ingredient> available = ingredientRepo.getAll();
                for (int i = 0; i < available.size(); i++) {
                    System.out.printf("    %d. %s%n", i + 1, available.get(i));
                }
                System.out.println("    0. Завершить добавление");
                int idx = ConsoleHelper.readInt("  Номер ингредиента: ") - 1;
                if (idx < 0) break;
                if (idx >= available.size()) { System.out.println("  ⚠ Неверный номер!"); continue; }
                pizza.addIngredient(available.get(idx));
                System.out.println("  ✓ Добавлен: " + available.get(idx).getName());
            }
        }

        pizzaRepo.add(pizza);
        System.out.println("  ✓ Пицца создана: " + pizza);
    }

    private void edit() {
        List<Pizza> all = pizzaRepo.getAll();
        Pizza selected = ConsoleHelper.selectFromList(all, "Выберите номер: ");
        if (selected == null) return;

        String newName = ConsoleHelper.readLine("Новое название (Enter — оставить): ");
        if (!newName.isEmpty()) selected.setName(newName);

        if (ConsoleHelper.readBoolean("Сменить основу?")) {
            PizzaBase newBase = ConsoleHelper.selectFromList(baseRepo.getAll(), "Новая основа: ");
            if (newBase != null) selected.setBase(newBase);
        }

        if (ConsoleHelper.readBoolean("Изменить ингредиенты?")) {
            selected.getIngredients().clear();
            System.out.println("  Добавьте ингредиенты (0 — завершить):");
            while (true) {
                List<Ingredient> available = ingredientRepo.getAll();
                for (int i = 0; i < available.size(); i++) {
                    System.out.printf("    %d. %s%n", i + 1, available.get(i));
                }
                System.out.println("    0. Завершить");
                int idx = ConsoleHelper.readInt("  Номер: ") - 1;
                if (idx < 0) break;
                if (idx >= available.size()) continue;
                selected.addIngredient(available.get(idx));
                System.out.println("  ✓ Добавлен: " + available.get(idx).getName());
            }
        }

        pizzaRepo.update(selected);
        System.out.println("  ✓ Обновлено: " + selected);
    }

    private void delete() {
        List<Pizza> all = pizzaRepo.getAll();
        Pizza selected = ConsoleHelper.selectFromList(all, "Выберите номер для удаления: ");
        if (selected == null) return;
        pizzaRepo.delete(selected.getId());
        System.out.println("  ✓ Удалено: " + selected.getName());
    }

    private void details() {
        List<Pizza> all = pizzaRepo.getAll();
        Pizza selected = ConsoleHelper.selectFromList(all, "Выберите номер: ");
        if (selected == null) return;

        ConsoleHelper.printHeader("Подробности: " + selected.getName());
        System.out.println("  ID: " + selected.getId());
        System.out.println("  Основа: " + selected.getBase());
        System.out.println("  Ингредиенты:");
        if (selected.getIngredients().isEmpty()) {
            System.out.println("    (нет)");
        } else {
            for (Ingredient ing : selected.getIngredients()) {
                System.out.println("    • " + ing);
            }
        }
        System.out.printf("  Итого: %.2f руб.%n", selected.calculateCost());
    }

    private void searchByName() {
        String query = ConsoleHelper.readLine("Поиск по названию: ").toLowerCase();
        List<Pizza> results = filterService.filter(pizzaRepo.getAll(),
                p -> p.getName().toLowerCase().contains(query));
        if (results.isEmpty()) { System.out.println("  Ничего не найдено."); return; }
        results.forEach(p -> System.out.println("  • " + p));
    }

    private void filterByIngredient() {
        String query = ConsoleHelper.readLine("Название ингредиента: ").toLowerCase();
        List<Pizza> results = filterService.filter(pizzaRepo.getAll(),
                p -> p.getIngredients().stream()
                        .anyMatch(i -> i.getName().toLowerCase().contains(query)));
        if (results.isEmpty()) { System.out.println("  Ничего не найдено."); return; }
        System.out.println("  Пиццы с ингредиентом '" + query + "':");
        results.forEach(p -> System.out.println("  • " + p));
    }

    private void sortByCost() {
        List<Pizza> all = pizzaRepo.getAll();
        Collections.sort(all, Comparators.PIZZA_BY_COST);
        all.forEach(p -> System.out.println("  • " + p));
    }

    private void sortByName() {
        List<Pizza> all = pizzaRepo.getAll();
        Collections.sort(all, Comparators.PIZZA_BY_NAME);
        all.forEach(p -> System.out.println("  • " + p));
    }
}
