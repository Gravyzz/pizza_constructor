package com.pizza.util;

import java.util.List;
import java.util.function.Predicate;
import java.util.stream.Collectors;


 // Обобщённый (generic) сервис фильтрации с использованием Predicate.
 //Позволяет фильтровать любые списки по произвольным условиям.
 //@param <T> тип элемента

public class FilterService<T> {


     //Отфильтровать список по предикату.
     //@param items исходный список
     //@param predicate условие фильтрации
     //@return отфильтрованный список

    public List<T> filter(List<T> items, Predicate<T> predicate) {
        return items.stream().filter(predicate).collect(Collectors.toList());
    }

     //Отфильтровать по нескольким условиям (AND).
    public List<T> filterAll(List<T> items, List<Predicate<T>> predicates) {
        Predicate<T> combined = predicates.stream().reduce(Predicate::and).orElse(t -> true);
        return items.stream().filter(combined).collect(Collectors.toList());
    }
}
