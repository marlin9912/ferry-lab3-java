package org.ferry.service.exception;

/**
 * Непроверяемое: некорректный промокод (пустой, с пробелами/спецсимволами, скидка вне 1..100%).
 */
public class InvalidPromoCodeException extends RuntimeException {
    public InvalidPromoCodeException(String message) {
        super(message);
    }
}
