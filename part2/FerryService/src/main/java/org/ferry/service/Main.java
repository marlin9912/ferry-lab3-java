package org.ferry.service;

import java.time.LocalDate;
import java.util.List;
import org.ferry.service.billing.FerryTerminal;
import org.ferry.service.billing.TestDataGenerator;
import org.ferry.service.exception.InsufficientFundsException;
import org.ferry.service.exception.InvalidTicketException;
import org.ferry.service.exception.PromoCodeExpiredException;
import org.ferry.service.exception.TicketNotFoundException;
import org.ferry.service.model.FerryTicket;
import org.ferry.service.model.Option;
import org.ferry.service.model.PassengerTicket;
import org.ferry.service.model.PromoCode;
import org.ferry.service.service.impl.EmailNotification;

public class Main {
    private static final int CLIENTS = 50;
    private static final double VIP_THRESHOLD = 20000.0;

    public static void main(String[] args) {
        System.out.println("=== FerryService: ЛР3 ч.2 — Lombok, Datafaker, Stream API ===");
        FerryTerminal terminal = new FerryTerminal(new EmailNotification());

        // 1. Генерируем 50 клиентов
        int duplicates = new TestDataGenerator(42).fillDatabase(terminal, CLIENTS);
        System.out.printf("Сгенерировано клиентов: %d (пропущено дублей: %d)%n", terminal.getClientsCount(), duplicates);

        // 2. Ручной клиент через билдер + промокод
        try {
            FerryTicket ivan = PassengerTicket.builder()
                    .ownerName("Иван Петров")
                    .basePrice(1200.0)
                    .tariff(FerryTicket.TARIFF_CAR)
                    .balance(10000.0)
                    .option(new Option("Место на автопалубе", 1500.0))
                    .option(new Option("Питание", 600.0))
                    .build();
            ivan.applyPromo(new PromoCode("SEA10", 10.0, LocalDate.of(2026, 12, 31)), LocalDate.of(2026, 12, 10));
            terminal.registerTicket("ivan@mail.ru", ivan);
            System.out.println("Создан через @Builder: " + ivan);
        } catch (Exception e) {
            System.out.println("[ОШИБКА] " + e.getMessage());
        }

        // 3. Аналитика Stream API
        System.out.println("\n--- Аналитика (Stream API) ---");
        System.out.printf("Клиентов в базе: %d%n", terminal.getClientsCount());
        System.out.printf("Стоимость всех билетов в базе: %.2f руб.%n", terminal.calculateTotalRevenue());
        System.out.printf("Средняя цена билета: %.2f руб.%n", terminal.averagePrice());
        System.out.println("Билетов по тарифам: " + terminal.groupByTariff());
        System.out.println("Билетов с тарифом CAR: " + terminal.countByTariff(FerryTicket.TARIFF_CAR));
        List<FerryTicket> vip = terminal.findVipClients(VIP_THRESHOLD);
        System.out.printf("VIP-клиентов (билет дороже %.0f руб.): %d%n", VIP_THRESHOLD, vip.size());
        System.out.println("Топ-3 самых дорогих билета:");
        terminal.topExpensive(3).forEach(t ->
                System.out.printf("  %-35s %-10s %10.2f руб.%n", t.getOwnerName(), t.getTariff(), t.calculateFinalPrice()));

        // 4. Оплаты и обработка исключений
        System.out.println("\n--- Оплаты ---");
        for (String email : List.of("ivan@mail.ru", "fake@mail.com")) {
            try {
                terminal.processPaymentByEmail(email);
            } catch (TicketNotFoundException | InsufficientFundsException e) {
                System.out.println("[ПЕРЕХВАЧЕНО] " + e.getClass().getSimpleName() + ": " + e.getMessage());
            }
        }
        try {
            PassengerTicket.builder().ownerName("Ольга").basePrice(-50.0).tariff("CAR").build();
        } catch (InvalidTicketException e) {
            System.out.println("[ПЕРЕХВАЧЕНО] InvalidTicketException: " + e.getMessage());
        }
        try {
            new PassengerTicket("Пётр", 1000.0, "CAR", 0, null)
                    .applyPromo(new PromoCode("SUMMER26", 15.0, LocalDate.of(2026, 8, 31)), LocalDate.of(2026, 12, 10));
        } catch (PromoCodeExpiredException e) {
            System.out.println("[ПЕРЕХВАЧЕНО] PromoCodeExpiredException: " + e.getMessage());
        }

        FerryTerminal.printGlobalStats();
        System.out.println("Программа завершилась без ошибок.");
    }
}
