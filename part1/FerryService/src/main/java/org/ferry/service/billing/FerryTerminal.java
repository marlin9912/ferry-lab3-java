package org.ferry.service.billing;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import org.ferry.service.exception.DuplicateTicketException;
import org.ferry.service.exception.InsufficientFundsException;
import org.ferry.service.exception.InvalidEmailException;
import org.ferry.service.exception.TicketNotFoundException;
import org.ferry.service.model.FerryTicket;
import org.ferry.service.service.NotificationService;

/**
 * Паромный терминал: «база данных» билетов в HashMap (ключ — Email клиента).
 */
public class FerryTerminal {
    /** Простая проверка Email: имя@домен.зона, без пробелов. */
    private static final String EMAIL_PATTERN = "^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)*\\.[A-Za-z]{2,}$";

    private static int totalTicketsCount = 0;
    private static double totalRevenue = 0;

    private final Map<String, FerryTicket> database = new HashMap<>();
    private final NotificationService notificationService;

    public FerryTerminal(NotificationService notificationService) {
        this.notificationService = Objects.requireNonNull(notificationService,
                "Сервис уведомлений не может быть null");
    }

    /** Зарегистрировать клиента. Email проверяется и должен быть уникальным. */
    public void registerTicket(String email, FerryTicket ticket) throws DuplicateTicketException {
        if (email == null || !email.matches(EMAIL_PATTERN)) {
            throw new InvalidEmailException("Некорректный Email: \"" + email + "\"");
        }
        if (ticket == null) {
            throw new IllegalArgumentException("Билет не может быть null");
        }
        String key = email.toLowerCase();
        if (database.containsKey(key)) {
            throw new DuplicateTicketException("Клиент с email " + key + " уже зарегистрирован!");
        }
        database.put(key, ticket);
    }

    /** Найти билет по Email. */
    public FerryTicket findByEmail(String email) throws TicketNotFoundException {
        FerryTicket ticket = database.get(email == null ? null : email.toLowerCase());
        if (ticket == null) {
            throw new TicketNotFoundException("Пользователь с email " + email
                    + " не зарегистрирован в FerryService!");
        }
        return ticket;
    }

    /** Оплатить билет клиента по Email: найти, посчитать, проверить баланс, списать, уведомить. */
    public void processPaymentByEmail(String email) throws TicketNotFoundException, InsufficientFundsException {
        FerryTicket ticket = findByEmail(email);
        double price = ticket.calculateFinalPrice();
        if (ticket.getBalance() < price) {
            throw new InsufficientFundsException(String.format(
                    "У клиента %s на балансе %.2f руб., а нужно %.2f руб.",
                    ticket.getOwnerName(), ticket.getBalance(), price));
        }
        ticket.withdraw(price);
        totalTicketsCount++;
        totalRevenue += price;

        String message = String.format("Билет оплачен. Клиент: %s (%s). Тариф: %s. Опций: %d. Списано: %.2f руб.",
                ticket.getOwnerName(), ticket.getClientType(), ticket.getTariff(),
                ticket.getOptions().size(), price);
        notificationService.sendNotification(message, email);
    }

    public int getClientsCount() {
        return database.size();
    }

    public static int getTotalTicketsCount() {
        return totalTicketsCount;
    }

    public static double getTotalRevenue() {
        return totalRevenue;
    }

    public static void printGlobalStats() {
        System.out.println();
        System.out.println("==================================================");
        System.out.println("      ГЛОБАЛЬНАЯ СТАТИСТИКА ПАРОМНОГО ТЕРМИНАЛА    ");
        System.out.println("==================================================");
        System.out.printf("Всего оплачено билетов: %d%n", totalTicketsCount);
        System.out.printf("Общая выручка: %.2f руб.%n", totalRevenue);
        System.out.println("==================================================");
    }
}
