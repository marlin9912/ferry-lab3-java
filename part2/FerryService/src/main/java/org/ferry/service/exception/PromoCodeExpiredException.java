package org.ferry.service.exception;

/**
 * Проверяемое: срок действия промокода истёк.
 */
public class PromoCodeExpiredException extends Exception {
    public PromoCodeExpiredException(String message) {
        super(message);
    }
}
