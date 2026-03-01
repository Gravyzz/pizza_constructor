package com.pizza.model;

import java.util.UUID;


 //Базовый класс для всех сущностей системы.
 //Содержит уникальный идентификатор (UUID).

public abstract class BaseEntity {
    // Уникальный идентификатор сущности
    private final UUID id;

    public BaseEntity() {
        this.id = UUID.randomUUID();
    }

    public BaseEntity(UUID id) {
        this.id = id;
    }

    public UUID getId() {
        return id;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        BaseEntity that = (BaseEntity) o;
        return id.equals(that.id);
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }
}
