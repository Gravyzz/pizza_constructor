package com.pizza.ui;

import com.pizza.model.Ingredient;
import com.pizza.service.Repository;
import com.pizza.util.ConsoleHelper;
import com.pizza.util.Comparators;
import com.pizza.util.FilterService;

import java.util.Collections;
import java.util.List;


 //Меню управления ингредиентами (CRUD + фильтрация + сортировка).

public class IngredientMenu {
    private final Repository<Ingredient> repository;
    private final FilterService<Ingredient> filterService = new FilterService<>();

    public IngredientMenu(Repository<Ingredient> repository) {
        this.repository = repository;
    }

    public void show() {
        while (true) {
            ConsoleHelper.printHeader("🧂 ИНГРЕДИЕНТЫ");
            System.out.println("  1. Список всех ингредиентов");
            System.out.println("  2. Добавить ингредиент");
            System.out.println("  3. Редактировать ингредиент");
            System.out.println("  4. Удалить ингредиент");
            System.out.println("  5. Поиск по названию");
            System.out.println("  6. Сортировать по стоимости");
            System.out.println("  7. Сортировать по названию");
            System.out.println("  0. Назад");

            int choice = ConsoleHelper.readInt("Выберите: ");
            switch (choice) {
                case 1: listAll(); break;
                case 2: add(); break;
                case 3: edit(); break;
                case 4: delete(); break;
                case 5: search(); break;
                case 6: sortByCost(); break;
                case 7: sortByName(); break;
                case 0: return;
                default: System.out.println("  ⚠ Неверный пункт!");
            }
        }
    }

    private void listAll() {
        List<Ingredient> all = repository.getAll();
        if (all.isEmpty()) {
            System.out.println("  Ингредиентов нет.");
            return;
        }
        System.out.println("  Всего ингредиентов: " + all.size());
        for (int i = 0; i < all.size(); i++) {
            System.out.printf("  %d. %s%n", i + 1, all.get(i));
        }
    }

    private void add() {
        String name = ConsoleHelper.readLine("Название: ");
        double cost = ConsoleHelper.readDouble("Стоимость (руб.): ");
        Ingredient ingredient = new Ingredient(name, cost);
        repository.add(ingredient);
        System.out.println("  ✓ Ингредиент добавлен: " + ingredient);
    }

    private void edit() {
        List<Ingredient> all = repository.getAll();
        Ingredient selected = ConsoleHelper.selectFromList(all, "Выберите номер для редактирования: ");
        if (selected == null) return;

        String newName = ConsoleHelper.readLine("Новое название (Enter — оставить '" + selected.getName() + "'): ");
        if (!newName.isEmpty()) selected.setName(newName);

        String costStr = ConsoleHelper.readLine("Новая стоимость (Enter — оставить " + selected.getCost() + "): ");
        if (!costStr.isEmpty()) {
            try {
                selected.setCost(Double.parseDouble(costStr.replace(',', '.')));
            } catch (NumberFormatException e) {
                System.out.println("  ⚠ Неверный формат числа.");
            }
        }
        repository.update(selected);
        System.out.println("  ✓ Обновлено: " + selected);
    }

    private void delete() {
        List<Ingredient> all = repository.getAll();
        Ingredient selected = ConsoleHelper.selectFromList(all, "Выберите номер для удаления: ");
        if (selected == null) return;
        repository.delete(selected.getId());
        System.out.println("  ✓ Удалено: " + selected.getName());
    }

    private void search() {
        String query = ConsoleHelper.readLine("Поиск по названию: ").toLowerCase();
        List<Ingredient> results = filterService.filter(repository.getAll(),
                i -> i.getName().toLowerCase().contains(query));
        if (results.isEmpty()) {
            System.out.println("  Ничего не найдено.");
        } else {
            results.forEach(i -> System.out.println("  • " + i));
        }
    }

    private void sortByCost() {
        List<Ingredient> all = repository.getAll();
        Collections.sort(all, Comparators.INGREDIENT_BY_COST);
        all.forEach(i -> System.out.println("  • " + i));
    }

    private void sortByName() {
        List<Ingredient> all = repository.getAll();
        Collections.sort(all, Comparators.INGREDIENT_BY_NAME);
        all.forEach(i -> System.out.println("  • " + i));
    }
}
