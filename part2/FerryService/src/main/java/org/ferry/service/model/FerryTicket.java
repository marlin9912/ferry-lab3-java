package org.ferry.service.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.ToString;
import org.ferry.service.exception.InvalidTicketException;
import org.ferry.service.exception.PromoCodeExpiredException;

/**
 * Абстрактный билет на паром со списком опций. Геттеры и toString — Lombok.
 */
@Getter
@ToString
public abstract class FerryTicket {
    public static final String TARIFF_PEDESTRIAN = "PEDESTRIAN";
    public static final String TARIFF_MOTORCYCLE = "MOTORCYCLE";
    public static final String TARIFF_CAR = "CAR";

    private static final double PEDESTRIAN_MULTIPLIER = 1.0; // +0%
    private static final double MOTORCYCLE_MULTIPLIER = 2.0; // +100%
    private static final double CAR_MULTIPLIER = 3.5;        // +250%

    private final String ownerName;
    private final double basePrice;
    private final String tariff;
    @Getter(AccessLevel.NONE) // свой геттер ниже: отдаёт список только для чтения
    private final List<Option> options = new ArrayList<>();
    private PromoCode promoCode = null;
    private double balance;

    protected FerryTicket(String ownerName, double basePrice, String tariff, double balance, List<Option> options) {
        if (ownerName == null || ownerName.isBlank()) {
            throw new InvalidTicketException("Имя владельца билета не может быть пустым");
        }
        if (basePrice <= 0) {
            throw new InvalidTicketException("Базовая цена должна быть больше нуля, а передано: " + basePrice);
        }
        if (balance < 0) {
            throw new InvalidTicketException("Баланс не может быть отрицательным: " + balance);
        }
        this.ownerName = ownerName;
        this.basePrice = basePrice;
        this.tariff = tariff == null ? "" : tariff.toUpperCase();
        getTariffMultiplier(); // неизвестный тариф -> исключение сразу при создании
        this.balance = balance;
        if (options != null) {
            options.forEach(this::addOption);
        }
    }

    public abstract double calculateFinalPrice();

    public abstract String getClientType();

    protected double getTariffMultiplier() {
        return switch (tariff) {
            case TARIFF_PEDESTRIAN -> PEDESTRIAN_MULTIPLIER;
            case TARIFF_MOTORCYCLE -> MOTORCYCLE_MULTIPLIER;
            case TARIFF_CAR -> CAR_MULTIPLIER;
            default -> throw new InvalidTicketException("Неизвестный тариф: \"" + tariff + "\"");
        };
    }

    public void addOption(Option option) {
        if (option == null) {
            throw new IllegalArgumentException("Опция не может быть null");
        }
        options.add(option);
    }

    public void applyPromo(PromoCode promo, LocalDate today) throws PromoCodeExpiredException {
        if (promo == null) {
            throw new IllegalArgumentException("Промокод не может быть null");
        }
        if (promo.isExpired(today)) {
            throw new PromoCodeExpiredException("Промокод " + promo.getCode()
                    + " истёк " + promo.getExpirationDate());
        }
        this.promoCode = promo;
    }

    protected double applyDiscount(double price) {
        if (promoCode != null) {
            price = price * (1 - promoCode.getDiscountPercent() / 100.0);
        }
        return Math.round(price * 100.0) / 100.0;
    }

    public void withdraw(double amount) {
        balance -= amount;
    }

    public List<Option> getOptions() {
        return Collections.unmodifiableList(options);
    }
}
