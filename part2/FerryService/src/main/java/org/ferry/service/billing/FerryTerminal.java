package org.ferry.service.billing;

import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.ferry.service.exception.DuplicateTicketException;
import org.ferry.service.exception.InsufficientFundsException;
import org.ferry.service.exception.InvalidEmailException;
import org.ferry.service.exception.TicketNotFoundException;
import org.ferry.service.model.FerryTicket;
import org.ferry.service.service.NotificationService;

/**
 * Паромный терминал: база билетов в HashMap и аналитика на Stream API.
 * @RequiredArgsConstructor создаёт конструктор для final-поля notificationService (DI),
 * @NonNull добавляет в него проверку на null.
 */
@Slf4j
@RequiredArgsConstructor
public class FerryTerminal {
    private static final String EMAIL_PATTERN = "^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)*\\.[A-Za-z]{2,}$";

    private static int totalTicketsCount = 0;
    private static double totalRevenue = 0;

    private final Map<String, FerryTicket> database = new HashMap<>();
    @NonNull
    private final NotificationService notificationService;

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

    public FerryTicket findByEmail(String email) throws TicketNotFoundException {
        FerryTicket ticket = database.get(email == null ? null : email.toLowerCase());
        if (ticket == null) {
            throw new TicketNotFoundException("Пользователь с email " + email
                    + " не зарегистрирован в FerryService!");
        }
        return ticket;
    }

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

    // ===================== Аналитика: только Stream API, без циклов =====================

    /** Все клиенты, чей билет дороже порога. */
    public List<FerryTicket> findVipClients(double minPrice) {
        return database.values().stream()
                .filter(ticket -> ticket.calculateFinalPrice() > minPrice)
                .toList();
    }

    /** Сколько стоят все билеты в базе вместе. */
    public double calculateTotalRevenue() {
        double sum = database.values().stream()
                .mapToDouble(FerryTicket::calculateFinalPrice)
                .sum();
        return Math.round(sum * 100.0) / 100.0;
    }

    /** Сколько билетов с указанным тарифом. */
    public long countByTariff(String tariff) {
        return database.values().stream()
                .filter(ticket -> ticket.getTariff().equalsIgnoreCase(tariff))
                .count();
    }

    /** Количество билетов по каждому тарифу. */
    public Map<String, Long> groupByTariff() {
        return database.values().stream()
                .collect(Collectors.groupingBy(FerryTicket::getTariff, TreeMap::new, Collectors.counting()));
    }

    /** Средняя цена билета. */
    public double averagePrice() {
        return database.values().stream()
                .mapToDouble(FerryTicket::calculateFinalPrice)
                .average()
                .orElse(0);
    }

    /** N самых дорогих билетов. */
    public List<FerryTicket> topExpensive(int n) {
        return database.values().stream()
                .sorted(Comparator.comparingDouble(FerryTicket::calculateFinalPrice).reversed())
                .limit(n)
                .toList();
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
        log.info("ИТОГО оплачено билетов: {}, выручка: {} руб.", totalTicketsCount,
                String.format("%.2f", totalRevenue));
    }
}
