package com.pizza.util;

import java.util.List;
import java.util.Scanner;
import java.util.UUID;

 //Утилитный класс для работы с консолью.
 //Упрощает ввод/вывод данных.

public class ConsoleHelper {
    private static final Scanner scanner = new Scanner(System.in);

    //Прочитать строку
    public static String readLine(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }

    // Прочитать целое число
    public static int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                int val = Integer.parseInt(scanner.nextLine().trim());
                return val;
            } catch (NumberFormatException e) {
                System.out.println("  ⚠ Введите целое число!");
            }
        }
    }

    // Прочитать дробное число
    public static double readDouble(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                double val = Double.parseDouble(scanner.nextLine().trim().replace(',', '.'));
                return val;
            } catch (NumberFormatException e) {
                System.out.println("  ⚠ Введите число!");
            }
        }
    }


    public static boolean readBoolean(String prompt) {
        while (true) {
            String input = readLine(prompt + " (да/нет): ").toLowerCase();
            if (input.equals("да") || input.equals("д") || input.equals("y")) return true;
            if (input.equals("нет") || input.equals("н") || input.equals("n")) return false;
            System.out.println("  ⚠ Введите 'да' или 'нет'!");
        }
    }

    // Выбрать элемент из списка по номеру
    public static <T> T selectFromList(List<T> items, String prompt) {
        if (items.isEmpty()) {
            System.out.println("  Список пуст.");
            return null;
        }
        for (int i = 0; i < items.size(); i++) {
            System.out.printf("  %d. %s%n", i + 1, items.get(i));
        }
        int index = readInt(prompt) - 1;
        if (index < 0 || index >= items.size()) {
            System.out.println("  ⚠ Неверный номер!");
            return null;
        }
        return items.get(index);
    }

    // Парсинг UUID из строки (первые 8 символов или полный)
    public static UUID parseUUID(String input, List<? extends com.pizza.model.BaseEntity> entities) {
        for (var entity : entities) {
            if (entity.getId().toString().startsWith(input) || entity.getId().toString().equals(input)) {
                return entity.getId();
            }
        }
        return null;
    }


    public static void printSeparator() {
        System.out.println("─".repeat(50));
    }

    public static void printHeader(String title) {
        System.out.println();
        printSeparator();
        System.out.println("  " + title);
        printSeparator();
    }
}
