package org.ferry.service.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import org.ferry.service.exception.InvalidTicketException;
import org.ferry.service.exception.PromoCodeExpiredException;

/**
 * Абстрактный билет на паром. Теперь хранит СПИСОК опций, а не одну.
 */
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
    private final List<Option> options = new ArrayList<>();
    private PromoCode promoCode = null;
    private double balance;

    protected FerryTicket(String ownerName, double basePrice, String tariff, double balance) {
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
    }

    /** Каждый тип билета считает цену по-своему, обходя список опций. */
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

    /** Добавить опцию в список. null запрещён. */
    public void addOption(Option option) {
        if (option == null) {
            throw new IllegalArgumentException("Опция не может быть null");
        }
        options.add(option);
    }

    /** Применить промокод, если он ещё действует на указанную дату. */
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

    /** Применить скидку промокода (если он есть) и округлить до копеек. */
    protected double applyDiscount(double price) {
        if (promoCode != null) {
            price = price * (1 - promoCode.getDiscountPercent() / 100.0);
        }
        return Math.round(price * 100.0) / 100.0;
    }

    /** Списать деньги с баланса (проверку достаточности делает терминал). */
    public void withdraw(double amount) {
        balance -= amount;
    }

    public String getOwnerName() {
        return ownerName;
    }

    public double getBasePrice() {
        return basePrice;
    }

    public String getTariff() {
        return tariff;
    }

    /** Наружу отдаём список только для чтения, чтобы его не меняли в обход addOption. */
    public List<Option> getOptions() {
        return Collections.unmodifiableList(options);
    }

    public PromoCode getPromoCode() {
        return promoCode;
    }

    public double getBalance() {
        return balance;
    }
}
