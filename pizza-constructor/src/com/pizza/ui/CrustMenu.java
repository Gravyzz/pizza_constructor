package com.pizza.ui;

import com.pizza.model.*;
import com.pizza.service.Repository;
import com.pizza.util.ConsoleHelper;
import com.pizza.util.FilterService;

import java.util.List;


 //Меню управления бортиками (CRUD + списки совместимости).

public class CrustMenu {
    private final Repository<Crust> crustRepo;
    private final Repository<Ingredient> ingredientRepo;
    private final Repository<Pizza> pizzaRepo;
    private final FilterService<Crust> filterService = new FilterService<>();

    public CrustMenu(Repository<Crust> crustRepo, Repository<Ingredient> ingredientRepo,
                     Repository<Pizza> pizzaRepo) {
        this.crustRepo = crustRepo;
        this.ingredientRepo = ingredientRepo;
        this.pizzaRepo = pizzaRepo;
    }

    public void show() {
        while (true) {
            ConsoleHelper.printHeader("🔘 БОРТИКИ");
            System.out.println("  1. Список всех бортиков");
            System.out.println("  2. Создать бортик");
            System.out.println("  3. Редактировать бортик");
            System.out.println("  4. Удалить бортик");
            System.out.println("  5. Управление списком совместимости");
            System.out.println("  6. Поиск по названию");
            System.out.println("  0. Назад");

            int choice = ConsoleHelper.readInt("Выберите: ");
            switch (choice) {
                case 1: listAll(); break;
                case 2: create(); break;
                case 3: edit(); break;
                case 4: delete(); break;
                case 5: manageCompatibility(); break;
                case 6: search(); break;
                case 0: return;
                default: System.out.println("  ⚠ Неверный пункт!");
            }
        }
    }

    private void listAll() {
        List<Crust> all = crustRepo.getAll();
        if (all.isEmpty()) { System.out.println("  Бортиков нет."); return; }
        for (int i = 0; i < all.size(); i++) {
            System.out.printf("  %d. %s%n", i + 1, all.get(i));
        }
    }

    private void create() {
        if (ingredientRepo.getAll().isEmpty()) {
            System.out.println("  ⚠ Сначала создайте ингредиенты!");
            return;
        }
        String name = ConsoleHelper.readLine("Название бортика: ");
        System.out.println("  Выберите ингредиент для бортика:");
        Ingredient ingredient = ConsoleHelper.selectFromList(ingredientRepo.getAll(), "Номер: ");
        if (ingredient == null) return;

        boolean useAllowList = ConsoleHelper.readBoolean("Использовать белый список (да) или чёрный список (нет)?");

        Crust crust = new Crust(name, ingredient, useAllowList);
        crustRepo.add(crust);
        System.out.println("  ✓ Бортик создан: " + crust);
    }

    private void edit() {
        List<Crust> all = crustRepo.getAll();
        Crust selected = ConsoleHelper.selectFromList(all, "Выберите номер: ");
        if (selected == null) return;

        String newName = ConsoleHelper.readLine("Новое название (Enter — оставить): ");
        if (!newName.isEmpty()) selected.setName(newName);

        if (ConsoleHelper.readBoolean("Сменить ингредиент?")) {
            Ingredient newIng = ConsoleHelper.selectFromList(ingredientRepo.getAll(), "Новый ингредиент: ");
            if (newIng != null) selected.setIngredient(newIng);
        }

        crustRepo.update(selected);
        System.out.println("  ✓ Обновлено: " + selected);
    }

    private void delete() {
        List<Crust> all = crustRepo.getAll();
        Crust selected = ConsoleHelper.selectFromList(all, "Выберите номер для удаления: ");
        if (selected == null) return;
        crustRepo.delete(selected.getId());
        System.out.println("  ✓ Удалено: " + selected.getName());
    }

    private void manageCompatibility() {
        List<Crust> all = crustRepo.getAll();
        Crust selected = ConsoleHelper.selectFromList(all, "Выберите бортик: ");
        if (selected == null) return;

        String listType = selected.isUseAllowList() ? "БЕЛЫЙ" : "ЧЁРНЫЙ";
        System.out.println("  Тип списка: " + listType);
        System.out.println("  Текущий список ID: " + selected.getPizzaIdList().size() + " пицц");

        System.out.println("  1. Добавить пиццу в список");
        System.out.println("  2. Удалить пиццу из списка");
        System.out.println("  3. Показать совместимые пиццы");
        System.out.println("  0. Назад");

        int choice = ConsoleHelper.readInt("Выберите: ");
        switch (choice) {
            case 1:
                Pizza toAdd = ConsoleHelper.selectFromList(pizzaRepo.getAll(), "Пицца для добавления: ");
                if (toAdd != null) {
                    selected.addPizzaToList(toAdd);
                    System.out.println("  ✓ Добавлена в список.");
                }
                break;
            case 2:
                Pizza toRemove = ConsoleHelper.selectFromList(pizzaRepo.getAll(), "Пицца для удаления: ");
                if (toRemove != null) {
                    selected.removePizzaFromList(toRemove);
                    System.out.println("  ✓ Удалена из списка.");
                }
                break;
            case 3:
                System.out.println("  Совместимые пиццы:");
                FilterService<Pizza> pf = new FilterService<>();
                List<Pizza> compatible = pf.filter(pizzaRepo.getAll(), selected::isCompatibleWith);
                if (compatible.isEmpty()) { System.out.println("    (нет)"); }
                else { compatible.forEach(p -> System.out.println("    • " + p)); }
                break;
        }
    }

    private void search() {
        String query = ConsoleHelper.readLine("Поиск по названию: ").toLowerCase();
        List<Crust> results = filterService.filter(crustRepo.getAll(),
                c -> c.getName().toLowerCase().contains(query));
        if (results.isEmpty()) { System.out.println("  Ничего не найдено."); return; }
        results.forEach(c -> System.out.println("  • " + c));
    }
}
