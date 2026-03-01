package com.pizza.service;

import com.pizza.model.BaseEntity;

import java.util.*;

 //Обобщённая (generic) реализация репозитория в оперативной памяти.
 //Хранит сущности в HashMap по UUID.
 //@param <T> тип сущности, наследующий BaseEntity

public class InMemoryRepository<T extends BaseEntity> implements Repository<T> {

    private final Map<UUID, T> storage = new LinkedHashMap<>();

    @Override
    public void add(T entity) {
        storage.put(entity.getId(), entity);
    }

    @Override
    public T getById(UUID id) {
        return storage.get(id);
    }

    @Override
    public List<T> getAll() {
        return new ArrayList<>(storage.values());
    }

    @Override
    public void update(T entity) {
        if (storage.containsKey(entity.getId())) {
            storage.put(entity.getId(), entity);
        }
    }

    @Override
    public boolean delete(UUID id) {
        return storage.remove(id) != null;
    }

    @Override
    public int size() {
        return storage.size();
    }
}
