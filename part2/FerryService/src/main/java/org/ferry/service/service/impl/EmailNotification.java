package org.ferry.service.service.impl;

import lombok.extern.slf4j.Slf4j;
import org.ferry.service.service.NotificationService;

/** @Slf4j создаёт в классе поле log — логгер вместо System.out.println. */
@Slf4j
public class EmailNotification implements NotificationService {
    @Override
    public void sendNotification(String message, String recipient) {
        log.info("[EMAIL] На адрес {} отправлено письмо: {}", recipient, message);
    }
}
