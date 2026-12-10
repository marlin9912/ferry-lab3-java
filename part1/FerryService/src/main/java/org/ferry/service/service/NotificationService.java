package org.ferry.service.service;

/**
 * Контракт сервиса уведомлений.
 */
public interface NotificationService {
    void sendNotification(String message, String recipient);
}
