package com.pizza.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;


 //Заказ — содержит номер, список пицц (элементов), общую стоимость,
 //комментарий, время заказа и опциональное отложенное время.

public class Order extends BaseEntity implements Comparable<Order> {

    private int orderNumber;

    private List<OrderItem> items;

    private String comment;

    private LocalDateTime orderTime;

    private LocalDateTime deferredTime;

    private static int orderCounter = 1;

    public Order() {
        super();
        this.orderNumber = orderCounter++;
        this.items = new ArrayList<>();
        this.comment = "";
        this.orderTime = LocalDateTime.now();
    }

    public int getOrderNumber() { return orderNumber; }
    public List<OrderItem> getItems() { return items; }
    public String getComment() { return comment; }
    public void setComment(String comment) { this.comment = comment; }
    public LocalDateTime getOrderTime() { return orderTime; }
    public LocalDateTime getDeferredTime() { return deferredTime; }
    public void setDeferredTime(LocalDateTime deferredTime) { this.deferredTime = deferredTime; }


    public void addItem(OrderItem item) {
        items.add(item);
    }

    public void removeItem(OrderItem item) {
        items.remove(item);
    }

    public double calculateTotalCost() {
        return items.stream().mapToDouble(OrderItem::calculateCost).sum();
    }

    @Override
    public int compareTo(Order other) {
        return Integer.compare(this.orderNumber, other.orderNumber);
    }

    @Override
    public String toString() {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");
        String deferred = deferredTime != null ? ", доставка: " + deferredTime.format(fmt) : "";
        String commentStr = !comment.isEmpty() ? ", комм.: " + comment : "";
        return String.format("Заказ #%d | %s | %d поз. | %.2f руб.%s%s",
                orderNumber, orderTime.format(fmt), items.size(),
                calculateTotalCost(), deferred, commentStr);
    }
}
