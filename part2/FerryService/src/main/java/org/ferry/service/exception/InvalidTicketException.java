package org.ferry.service.exception;

/**
 * Непроверяемое: некорректные данные билета (цена <= 0, пустое имя, неизвестный тариф).
 */
public class InvalidTicketException extends RuntimeException {
    public InvalidTicketException(String message) {
        super(message);
    }
}
