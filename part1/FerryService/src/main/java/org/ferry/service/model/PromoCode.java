package org.ferry.service.model;

import java.time.LocalDate;
import org.ferry.service.exception.InvalidPromoCodeException;

/**
 * Промокод: текст кода, процент скидки и дата окончания действия.
 */
public class PromoCode {
    /** Только латинские буквы, цифры, «_» и «-», от 3 до 20 символов, без пробелов. */
    private static final String CODE_PATTERN = "^[A-Z0-9_-]{3,20}$";
    private static final double MAX_DISCOUNT = 100.0;

    private final String code;
    private final double discountPercent;
    private final LocalDate expirationDate;

    public PromoCode(String code, double discountPercent, LocalDate expirationDate) {
        if (code == null || !code.toUpperCase().matches(CODE_PATTERN)) {
            throw new InvalidPromoCodeException("Некорректный промокод: \"" + code + "\"");
        }
        if (discountPercent <= 0 || discountPercent > MAX_DISCOUNT) {
            throw new InvalidPromoCodeException("Скидка должна быть от 0 до 100%, а передано: " + discountPercent);
        }
        if (expirationDate == null) {
            throw new InvalidPromoCodeException("У промокода " + code + " не указан срок действия");
        }
        this.code = code.toUpperCase();
        this.discountPercent = discountPercent;
        this.expirationDate = expirationDate;
    }

    /** Истёк ли промокод на указанную дату. */
    public boolean isExpired(LocalDate date) {
        return date.isAfter(expirationDate);
    }

    public String getCode() {
        return code;
    }

    public double getDiscountPercent() {
        return discountPercent;
    }

    public LocalDate getExpirationDate() {
        return expirationDate;
    }

    @Override
    public String toString() {
        return String.format("%s (-%.0f%%, до %s)", code, discountPercent, expirationDate);
    }
}
