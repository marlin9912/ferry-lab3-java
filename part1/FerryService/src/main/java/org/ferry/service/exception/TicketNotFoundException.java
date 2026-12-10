package org.ferry.service.exception;

/**
 * Проверяемое: билет с таким Email не найден в базе терминала.
 */
public class TicketNotFoundException extends Exception {
    public TicketNotFoundException(String message) {
        super(message);
    }
}
