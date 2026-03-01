package com.pizza.ui;

import com.pizza.model.*;
import com.pizza.service.Repository;
import com.pizza.util.ConsoleHelper;
import com.pizza.util.Comparators;
import com.pizza.util.FilterService;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.*;


 //Меню управления заказами.
 //Поддерживает: обычные пиццы, кастомные, комбинированные,удвоение ингредиентов, кусочковую настройку, разделение счёта.


public class OrderMenu {
    private final Repository<Order> orderRepo;
    private final Repository<Pizza> pizzaRepo;
    private final Repository<Ingredient> ingredientRepo;
    private final Repository<PizzaBase> baseRepo;
    private final Repository<Crust> crustRepo;
    private final FilterService<Order> filterService = new FilterService<>();

    public OrderMenu(Repository<Order> orderRepo, Repository<Pizza> pizzaRepo,
                     Repository<Ingredient> ingredientRepo, Repository<PizzaBase> baseRepo,
                     Repository<Crust> crustRepo) {
        this.orderRepo = orderRepo;
        this.pizzaRepo = pizzaRepo;
        this.ingredientRepo = ingredientRepo;
        this.baseRepo = baseRepo;
        this.crustRepo = crustRepo;
    }

    public void show() {
        while (true) {
            ConsoleHelper.printHeader("📋 ЗАКАЗЫ");
            System.out.println("  1. Список всех заказов");
            System.out.println("  2. Создать заказ");
            System.out.println("  3. Подробности заказа");
            System.out.println("  4. Удалить заказ");
            System.out.println("  5. Фильтр по дате");
            System.out.println("  6. Сортировать по стоимости");
            System.out.println("  7. Сортировать по дате");
            System.out.println("  8. Разделение счёта");
            System.out.println("  0. Назад");

            int choice = ConsoleHelper.readInt("Выберите: ");
            switch (choice) {
                case 1: listAll(); break;
                case 2: createOrder(); break;
                case 3: details(); break;
                case 4: deleteOrder(); break;
                case 5: filterByDate(); break;
                case 6: sortByCost(); break;
                case 7: sortByDate(); break;
                case 8: splitBill(); break;
                case 0: return;
                default: System.out.println("  ⚠ Неверный пункт!");
            }
        }
    }

    private void listAll() {
        List<Order> all = orderRepo.getAll();
        if (all.isEmpty()) { System.out.println("  Заказов нет."); return; }
        for (int i = 0; i < all.size(); i++) {
            System.out.printf("  %d. %s%n", i + 1, all.get(i));
        }
    }

    private void createOrder() {
        Order order = new Order();
        System.out.println("  === Создание заказа #" + order.getOrderNumber() + " ===");

        // Добавление пицц в заказ
        boolean adding = true;
        while (adding) {
            System.out.println("\n  Добавить в заказ:");
            System.out.println("    1. Существующую пиццу");
            System.out.println("    2. Кастомную пиццу (не сохраняется)");
            System.out.println("    3. Комбинированную пиццу (половинки)");
            System.out.println("    0. Завершить добавление");

            int type = ConsoleHelper.readInt("  Тип: ");
            switch (type) {
                case 1: addExistingPizza(order); break;
                case 2: addCustomPizza(order); break;
                case 3: addCombinedPizza(order); break;
                case 0: adding = false; break;
                default: System.out.println("  ⚠ Неверный тип!");
            }
        }

        if (order.getItems().isEmpty()) {
            System.out.println("  ⚠ Заказ пуст, не сохранён.");
            return;
        }

        // Комментарий
        String comment = ConsoleHelper.readLine("Комментарий (Enter — пропустить): ");
        order.setComment(comment);

        // Отложенное время
        if (ConsoleHelper.readBoolean("Отложенный заказ?")) {
            String timeStr = ConsoleHelper.readLine("Дата и время доставки (дд.ММ.гггг ЧЧ:мм): ");
            try {
                DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");
                order.setDeferredTime(LocalDateTime.parse(timeStr, fmt));
            } catch (DateTimeParseException e) {
                System.out.println("  ⚠ Неверный формат даты, пропускаем.");
            }
        }

        orderRepo.add(order);
        System.out.printf("  ✓ Заказ #%d создан. Итого: %.2f руб.%n",
                order.getOrderNumber(), order.calculateTotalCost());
    }

    /** Добавить существующую пиццу в заказ */
    private void addExistingPizza(Order order) {
        if (pizzaRepo.getAll().isEmpty()) {
            System.out.println("  ⚠ Нет пицц в системе!");
            return;
        }
        Pizza pizza = ConsoleHelper.selectFromList(pizzaRepo.getAll(), "  Выберите пиццу: ");
        if (pizza == null) return;

        PizzaSize size = selectSize();
        OrderItem item = new OrderItem(pizza, size);

        // Удвоение ингредиентов
        if (!pizza.getIngredients().isEmpty() && ConsoleHelper.readBoolean("Удвоить ингредиенты?")) {
            System.out.println("  Выберите ингредиенты для удвоения (0 — завершить):");
            while (true) {
                List<Ingredient> ings = pizza.getIngredients();
                for (int i = 0; i < ings.size(); i++) {
                    System.out.printf("    %d. %s%n", i + 1, ings.get(i));
                }
                System.out.println("    0. Завершить");
                int idx = ConsoleHelper.readInt("  Номер: ") - 1;
                if (idx < 0) break;
                if (idx < ings.size()) {
                    item.doubleIngredient(ings.get(idx));
                    System.out.println("  ✓ Удвоен: " + ings.get(idx).getName());
                }
            }
        }

        // Бортик
        addCrustToItem(item, pizza);

        // Настройка кусочков
        if (ConsoleHelper.readBoolean("Настроить кусочки?")) {
            customizeSlices(item);
        }

        // Гости
        addGuestsToItem(item);

        order.addItem(item);
        System.out.printf("  ✓ Добавлена: %s [%s] — %.2f руб.%n",
                pizza.getName(), size.getDisplayName(), item.calculateCost());
    }

    /** Добавить кастомную пиццу */
    private void addCustomPizza(Order order) {
        if (baseRepo.getAll().isEmpty()) {
            System.out.println("  ⚠ Нет основ в системе!");
            return;
        }
        String name = ConsoleHelper.readLine("  Название кастомной пиццы: ");
        PizzaBase base = ConsoleHelper.selectFromList(baseRepo.getAll(), "  Основа: ");
        if (base == null) return;

        CustomPizza pizza = new CustomPizza(name, base);

        // Ингредиенты
        if (!ingredientRepo.getAll().isEmpty()) {
            System.out.println("  Добавьте ингредиенты (0 — завершить):");
            while (true) {
                List<Ingredient> avail = ingredientRepo.getAll();
                for (int i = 0; i < avail.size(); i++) {
                    System.out.printf("    %d. %s%n", i + 1, avail.get(i));
                }
                System.out.println("    0. Завершить");
                int idx = ConsoleHelper.readInt("  Номер: ") - 1;
                if (idx < 0) break;
                if (idx < avail.size()) {
                    pizza.addIngredient(avail.get(idx));
                    System.out.println("  ✓ Добавлен: " + avail.get(idx).getName());
                }
            }
        }

        PizzaSize size = selectSize();
        OrderItem item = new OrderItem(pizza, size);

        addCrustToItem(item, pizza);

        if (ConsoleHelper.readBoolean("Настроить кусочки?")) {
            customizeSlices(item);
        }
        addGuestsToItem(item);

        order.addItem(item);
        System.out.printf("  ✓ Кастомная пицца добавлена: %.2f руб.%n", item.calculateCost());
    }

    private void addCombinedPizza(Order order) {
        if (pizzaRepo.getAll().size() < 2) {
            System.out.println("  ⚠ Нужно минимум 2 пиццы в системе!");
            return;
        }
        System.out.println("  Выберите первую половину:");
        Pizza first = ConsoleHelper.selectFromList(pizzaRepo.getAll(), "  Пицца 1: ");
        if (first == null) return;

        System.out.println("  Выберите вторую половину:");
        Pizza second = ConsoleHelper.selectFromList(pizzaRepo.getAll(), "  Пицца 2: ");
        if (second == null) return;

        System.out.println("  Выберите общую основу:");
        PizzaBase sharedBase = ConsoleHelper.selectFromList(baseRepo.getAll(), "  Основа: ");
        if (sharedBase == null) return;

        String name = first.getName() + " + " + second.getName();
        CombinedPizza combo = new CombinedPizza(name, sharedBase, first, second);

        // Бортики для каждой половины
        if (!crustRepo.getAll().isEmpty()) {
            if (ConsoleHelper.readBoolean("Добавить бортик первой половине?")) {
                Crust c = ConsoleHelper.selectFromList(crustRepo.getAll(), "  Бортик 1: ");
                if (c != null) combo.setFirstCrust(c);
            }
            if (ConsoleHelper.readBoolean("Добавить бортик второй половине?")) {
                Crust c = ConsoleHelper.selectFromList(crustRepo.getAll(), "  Бортик 2: ");
                if (c != null) combo.setSecondCrust(c);
            }
        }

        PizzaSize size = selectSize();
        OrderItem item = new OrderItem(combo, size);

        if (ConsoleHelper.readBoolean("Настроить кусочки?")) {
            customizeSlices(item);
        }
        addGuestsToItem(item);

        order.addItem(item);
        System.out.printf("  ✓ Комбо-пицца добавлена: %.2f руб.%n", item.calculateCost());
    }


    private PizzaSize selectSize() {
        System.out.println("  Размер:");
        PizzaSize[] sizes = PizzaSize.values();
        for (int i = 0; i < sizes.length; i++) {
            System.out.printf("    %d. %s%n", i + 1, sizes[i]);
        }
        int idx = ConsoleHelper.readInt("  Номер: ") - 1;
        if (idx < 0 || idx >= sizes.length) return PizzaSize.MEDIUM;
        return sizes[idx];
    }


    private void addCrustToItem(OrderItem item, Pizza pizza) {
        if (crustRepo.getAll().isEmpty()) return;
        if (!ConsoleHelper.readBoolean("Добавить бортик?")) return;

        // Фильтруем совместимые бортики
        FilterService<Crust> cf = new FilterService<>();
        List<Crust> compatible = cf.filter(crustRepo.getAll(), c -> c.isCompatibleWith(pizza));
        if (compatible.isEmpty()) {
            System.out.println("  ⚠ Нет совместимых бортиков для этой пиццы.");
            return;
        }
        Crust crust = ConsoleHelper.selectFromList(compatible, "  Бортик: ");
        if (crust != null) item.setCrust(crust);
    }


    private void customizeSlices(OrderItem item) {
        if (ingredientRepo.getAll().isEmpty()) {
            System.out.println("  ⚠ Нет ингредиентов для настройки.");
            return;
        }

        while (true) {
            System.out.println("  Настройка кусочков (всего: " + item.getSlices().size() + "):");
            System.out.println("    1. Добавить ингредиент на конкретный кусочек");
            System.out.println("    2. Добавить ингредиент на диапазон кусочков");
            System.out.println("    3. Показать все кусочки");
            System.out.println("    0. Завершить настройку");

            int choice = ConsoleHelper.readInt("  Действие: ");
            if (choice == 0) break;

            switch (choice) {
                case 1: {
                    int sliceNum = ConsoleHelper.readInt("  Номер кусочка (1-" + item.getSlices().size() + "): ");
                    if (sliceNum < 1 || sliceNum > item.getSlices().size()) {
                        System.out.println("  ⚠ Неверный номер!"); break;
                    }
                    Ingredient ing = ConsoleHelper.selectFromList(ingredientRepo.getAll(), "  Ингредиент: ");
                    if (ing != null) {
                        item.getSlices().get(sliceNum - 1).addIngredient(ing);
                        System.out.println("  ✓ Добавлен на кусочек " + sliceNum);
                    }
                    break;
                }
                case 2: {
                    int start = ConsoleHelper.readInt("  С кусочка: ");
                    int end = ConsoleHelper.readInt("  По кусочек: ");
                    Ingredient ing = ConsoleHelper.selectFromList(ingredientRepo.getAll(), "  Ингредиент: ");
                    if (ing != null) {
                        item.addIngredientToSliceRange(ing, start, end);
                        System.out.printf("  ✓ Добавлен на кусочки %d-%d%n", start, end);
                    }
                    break;
                }
                case 3: {
                    for (Slice slice : item.getSlices()) {
                        System.out.println(slice);
                    }
                    break;
                }
            }
        }
    }


    private void addGuestsToItem(OrderItem item) {
        if (!ConsoleHelper.readBoolean("Разделить между гостями?")) return;

        while (true) {
            String guestName = ConsoleHelper.readLine("  Имя гостя (Enter — завершить): ");
            if (guestName.isEmpty()) break;
            item.addGuest(new Guest(guestName));
            System.out.println("  ✓ Гость добавлен: " + guestName);
        }
    }

    private void details() {
        List<Order> all = orderRepo.getAll();
        Order selected = ConsoleHelper.selectFromList(all, "Выберите заказ: ");
        if (selected == null) return;

        ConsoleHelper.printHeader("Заказ #" + selected.getOrderNumber());
        System.out.println("  ID: " + selected.getId());
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");
        System.out.println("  Время: " + selected.getOrderTime().format(fmt));
        if (selected.getDeferredTime() != null) {
            System.out.println("  Отложенная доставка: " + selected.getDeferredTime().format(fmt));
        }
        if (!selected.getComment().isEmpty()) {
            System.out.println("  Комментарий: " + selected.getComment());
        }
        System.out.println("  Позиции:");
        for (int i = 0; i < selected.getItems().size(); i++) {
            OrderItem item = selected.getItems().get(i);
            System.out.printf("    %d. %s%n", i + 1, item);

            // Удвоенные ингредиенты
            if (!item.getDoubledIngredients().isEmpty()) {
                System.out.print("       Удвоено: ");
                item.getDoubledIngredients().forEach(d -> System.out.print(d.getName() + " "));
                System.out.println();
            }

            // Гости
            if (!item.getGuests().isEmpty()) {
                System.out.println("       Гости: ");
                List<Double> shares = item.splitCostAmongGuests();
                for (int j = 0; j < item.getGuests().size(); j++) {
                    System.out.printf("         %s — %.2f руб.%n",
                            item.getGuests().get(j).getName(), shares.get(j));
                }
            }

            // Кусочки с настройкой
            boolean hasCustomSlices = item.getSlices().stream()
                    .anyMatch(s -> !s.getExtraIngredients().isEmpty());
            if (hasCustomSlices) {
                System.out.println("       Кусочки:");
                for (Slice s : item.getSlices()) {
                    if (!s.getExtraIngredients().isEmpty()) {
                        System.out.println("       " + s);
                    }
                }
            }
        }
        System.out.printf("  ИТОГО: %.2f руб.%n", selected.calculateTotalCost());
    }

    private void deleteOrder() {
        List<Order> all = orderRepo.getAll();
        Order selected = ConsoleHelper.selectFromList(all, "Выберите заказ для удаления: ");
        if (selected == null) return;
        orderRepo.delete(selected.getId());
        System.out.println("  ✓ Заказ #" + selected.getOrderNumber() + " удалён.");
    }

    private void filterByDate() {
        String dateStr = ConsoleHelper.readLine("Дата (дд.ММ.гггг): ");
        try {
            DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd.MM.yyyy");
            LocalDate targetDate = LocalDate.parse(dateStr, fmt);
            List<Order> results = filterService.filter(orderRepo.getAll(),
                    o -> o.getOrderTime().toLocalDate().equals(targetDate));
            if (results.isEmpty()) {
                System.out.println("  Заказов за эту дату нет.");
            } else {
                results.forEach(o -> System.out.println("  • " + o));
            }
        } catch (DateTimeParseException e) {
            System.out.println("  ⚠ Неверный формат даты!");
        }
    }

    private void sortByCost() {
        List<Order> all = orderRepo.getAll();
        Collections.sort(all, Comparators.ORDER_BY_COST);
        all.forEach(o -> System.out.println("  • " + o));
    }

    private void sortByDate() {
        List<Order> all = orderRepo.getAll();
        Collections.sort(all, Comparators.ORDER_BY_DATE);
        all.forEach(o -> System.out.println("  • " + o));
    }


    private void splitBill() {
        List<Order> all = orderRepo.getAll();
        Order selected = ConsoleHelper.selectFromList(all, "Выберите заказ: ");
        if (selected == null) return;

        ConsoleHelper.printHeader("Разделение счёта — Заказ #" + selected.getOrderNumber());

        // Собираем всех гостей и их суммы
        Map<String, Double> guestTotals = new LinkedHashMap<>();

        for (OrderItem item : selected.getItems()) {
            if (item.getGuests().isEmpty()) {
                guestTotals.merge("(без гостя)", item.calculateCost(), Double::sum);
            } else {
                List<Double> shares = item.splitCostAmongGuests();
                for (int i = 0; i < item.getGuests().size(); i++) {
                    String guestName = item.getGuests().get(i).getName();
                    guestTotals.merge(guestName, shares.get(i), Double::sum);
                }
            }
        }

        System.out.println("  Счёт по гостям:");
        double checkSum = 0;
        for (Map.Entry<String, Double> entry : guestTotals.entrySet()) {
            System.out.printf("    %s: %.2f руб.%n", entry.getKey(), entry.getValue());
            checkSum += entry.getValue();
        }
        System.out.printf("  Сумма: %.2f руб. (итого заказа: %.2f руб.)%n",
                checkSum, selected.calculateTotalCost());
    }
}
