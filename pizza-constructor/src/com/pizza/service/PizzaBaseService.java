package com.pizza.service;

import com.pizza.model.PizzaBase;

import java.util.List;

/**
 * Сервис для управления основами пиццы.
 * Проверяет бизнес-правило: стоимость неклассических основ
 * не должна превышать 20% стоимости классической.
 */
public class PizzaBaseService {
    private final Repository<PizzaBase> repository;

    public PizzaBaseService(Repository<PizzaBase> repository) {
        this.repository = repository;
    }

    public Repository<PizzaBase> getRepository() { return repository; }

    /**
     * Найти классическую основу (первую).
     */
    public PizzaBase findClassicBase() {
        for (PizzaBase base : repository.getAll()) {
            if (base.isClassic()) return base;
        }
        return null;
    }


     //Проверить, допустима ли стоимость для неклассической основы.
     //Стоимость не должна превышать 20% от стоимости классической.

    public boolean isValidNonClassicCost(double cost) {
        PizzaBase classic = findClassicBase();
        if (classic == null) return true; // Если нет классической, разрешаем
        double maxCost = classic.getCost() * 0.20;
        return cost <= maxCost;
    }


    public boolean addBase(PizzaBase base) {
        if (!base.isClassic() && !isValidNonClassicCost(base.getCost())) {
            return false;
        }
        repository.add(base);
        return true;
    }
}
