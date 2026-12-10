package org.ferry.service.exception;

/**
 * Проверяемое: клиент с таким Email уже зарегистрирован.
 */
public class DuplicateTicketException extends Exception {
    public DuplicateTicketException(String message) {
        super(message);
    }
}
