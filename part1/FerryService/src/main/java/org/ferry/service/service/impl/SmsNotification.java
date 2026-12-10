package org.ferry.service.service.impl;

import org.ferry.service.service.NotificationService;

public class SmsNotification implements NotificationService {
    @Override
    public void sendNotification(String message, String recipient) {
        System.out.printf("[SMS] Клиенту %s отправлено сообщение: %s%n", recipient, message);
    }
}
