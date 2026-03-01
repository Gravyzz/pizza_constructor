package com.pizza.model;


 // Основа (тесто) для пиццы.
 //Типы: классическое, чёрное, толстое и т.д.
 //Стоимость неклассических основ не должна превышать 20% стоимости классической.

public class PizzaBase extends BaseEntity implements Comparable<PizzaBase> {
    private String typeName;
    private double cost;
    private boolean classic;

    public PizzaBase(String typeName, double cost, boolean classic) {
        super();
        this.typeName = typeName;
        this.cost = cost;
        this.classic = classic;
    }

    public String getTypeName() { return typeName; }
    public void setTypeName(String typeName) { this.typeName = typeName; }
    public double getCost() { return cost; }
    public void setCost(double cost) { this.cost = cost; }
    public boolean isClassic() { return classic; }
    public void setClassic(boolean classic) { this.classic = classic; }

    @Override
    public int compareTo(PizzaBase other) {
        return this.typeName.compareToIgnoreCase(other.typeName);
    }

    @Override
    public String toString() {
        String type = classic ? "классическая" : "особая";
        return String.format("%s (%s, %.2f руб.) [%s]", typeName, type, cost, getId().toString().substring(0, 8));
    }
}
