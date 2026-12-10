package org.ferry.service.model;

/**
 * Дополнительная услуга к билету: место на автопалубе, каюта, питание и т.д.
 */
public class Option {
    private final String name;
    private final double price;

    public Option(String name, double price) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Название опции не может быть пустым");
        }
        if (price < 0) {
            throw new IllegalArgumentException("Цена опции не может быть отрицательной: " + price);
        }
        this.name = name;
        this.price = price;
    }

    public String getName() {
        return name;
    }

    public double getPrice() {
        return price;
    }

    @Override
    public String toString() {
        return String.format("%s (%.2f руб.)", name, price);
    }
}
