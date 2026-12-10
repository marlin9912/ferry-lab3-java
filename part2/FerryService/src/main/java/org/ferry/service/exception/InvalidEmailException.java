package org.ferry.service.exception;

/**
 * Непроверяемое: Email не прошёл проверку формата при регистрации.
 */
public class InvalidEmailException extends RuntimeException {
    public InvalidEmailException(String message) {
        super(message);
    }
}
