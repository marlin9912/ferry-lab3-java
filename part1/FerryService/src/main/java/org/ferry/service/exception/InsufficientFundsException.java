package org.ferry.service.exception;

/**
 * Проверяемое: на балансе клиента не хватает денег для оплаты.
 */
public class InsufficientFundsException extends Exception {
    public InsufficientFundsException(String message) {
        super(message);
    }
}
