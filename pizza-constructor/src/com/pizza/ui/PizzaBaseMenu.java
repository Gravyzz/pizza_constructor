package com.pizza.ui;

import com.pizza.model.PizzaBase;
import com.pizza.service.PizzaBaseService;
import com.pizza.util.ConsoleHelper;
import com.pizza.util.Comparators;
import com.pizza.util.FilterService;

import java.util.Collections;
import java.util.List;


 // Меню управления основами пиццы (CRUD + валидация стоимости).

public class PizzaBaseMenu {
    private final PizzaBaseService service;
    private final FilterService<PizzaBase> filterService = new FilterService<>();

    public PizzaBaseMenu(PizzaBaseService service) {
        this.service = service;
    }

    public void show() {
        while (true) {
            ConsoleHelper.printHeader("🫓 ОСНОВЫ (ТЕСТО)");
            System.out.println("  1. Список всех основ");
            System.out.println("  2. Добавить основу");
            System.out.println("  3. Редактировать основу");
            System.out.println("  4. Удалить основу");
            System.out.println("  5. Поиск по названию");
            System.out.println("  6. Сортировать по стоимости");
            System.out.println("  0. Назад");

            int choice = ConsoleHelper.readInt("Выберите: ");
            switch (choice) {
                case 1: listAll(); break;
                case 2: add(); break;
                case 3: edit(); break;
                case 4: delete(); break;
                case 5: search(); break;
                case 6: sortByCost(); break;
                case 0: return;
                default: System.out.println("  ⚠ Неверный пункт!");
            }
        }
    }

    private void listAll() {
        List<PizzaBase> all = service.getRepository().getAll();
        if (all.isEmpty()) {
            System.out.println("  Основ нет.");
            return;
        }
        for (int i = 0; i < all.size(); i++) {
            System.out.printf("  %d. %s%n", i + 1, all.get(i));
        }
    }

    private void add() {
        String name = ConsoleHelper.readLine("Название типа основы: ");
        double cost = ConsoleHelper.readDouble("Стоимость (руб.): ");
        boolean classic = ConsoleHelper.readBoolean("Классическая основа?");

        PizzaBase base = new PizzaBase(name, cost, classic);
        if (service.addBase(base)) {
            System.out.println("  ✓ Основа добавлена: " + base);
        } else {
            PizzaBase classicBase = service.findClassicBase();
            double maxCost = classicBase != null ? classicBase.getCost() * 0.20 : 0;
            System.out.printf("  ✗ Стоимость неклассической основы не должна превышать 20%% от классической (макс. %.2f руб.)%n", maxCost);
        }
    }

    private void edit() {
        List<PizzaBase> all = service.getRepository().getAll();
        PizzaBase selected = ConsoleHelper.selectFromList(all, "Выберите номер: ");
        if (selected == null) return;

        String newName = ConsoleHelper.readLine("Новое название (Enter — оставить): ");
        if (!newName.isEmpty()) selected.setTypeName(newName);

        String costStr = ConsoleHelper.readLine("Новая стоимость (Enter — оставить): ");
        if (!costStr.isEmpty()) {
            try {
                double newCost = Double.parseDouble(costStr.replace(',', '.'));
                if (!selected.isClassic() && !service.isValidNonClassicCost(newCost)) {
                    System.out.println("  ✗ Превышает 20% от стоимости классической основы!");
                    return;
                }
                selected.setCost(newCost);
            } catch (NumberFormatException e) {
                System.out.println("  ⚠ Неверный формат.");
            }
        }
        service.getRepository().update(selected);
        System.out.println("  ✓ Обновлено: " + selected);
    }

    private void delete() {
        List<PizzaBase> all = service.getRepository().getAll();
        PizzaBase selected = ConsoleHelper.selectFromList(all, "Выберите номер для удаления: ");
        if (selected == null) return;
        service.getRepository().delete(selected.getId());
        System.out.println("  ✓ Удалено: " + selected.getTypeName());
    }

    private void search() {
        String query = ConsoleHelper.readLine("Поиск по названию: ").toLowerCase();
        List<PizzaBase> results = filterService.filter(service.getRepository().getAll(),
                b -> b.getTypeName().toLowerCase().contains(query));
        if (results.isEmpty()) {
            System.out.println("  Ничего не найдено.");
        } else {
            results.forEach(b -> System.out.println("  • " + b));
        }
    }

    private void sortByCost() {
        List<PizzaBase> all = service.getRepository().getAll();
        Collections.sort(all, Comparators.BASE_BY_COST);
        all.forEach(b -> System.out.println("  • " + b));
    }
}
