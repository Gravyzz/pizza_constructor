package com.pizza.service;

import java.util.List;
import java.util.UUID;


 // Обобщённый (generic) интерфейс репозитория для CRUD-операций.
 // @param <T> тип сущности

public interface Repository<T> {

    void add(T entity);
    T getById(UUID id);

    List<T> getAll();

    void update(T entity);

    boolean delete(UUID id);

    int size();
}
