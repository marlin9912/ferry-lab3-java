package org.ferry.service.service.impl;

import lombok.extern.slf4j.Slf4j;
import org.ferry.service.service.NotificationService;

@Slf4j
public class SmsNotification implements NotificationService {
    @Override
    public void sendNotification(String message, String recipient) {
        log.info("[SMS] Клиенту {} отправлено сообщение: {}", recipient, message);
    }
}
