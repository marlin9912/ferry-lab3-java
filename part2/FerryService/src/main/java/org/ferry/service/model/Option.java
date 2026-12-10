package org.ferry.service.model;

import lombok.Getter;
import lombok.ToString;

/**
 * Дополнительная услуга к билету. Геттеры и toString генерирует Lombok.
 * Конструктор оставлен вручную, потому что в нём проверка данных.
 */
@Getter
@ToString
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
}
