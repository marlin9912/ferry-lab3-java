package org.ferry.service;

import java.time.LocalDate;
import org.ferry.service.billing.FerryTerminal;
import org.ferry.service.exception.DuplicateTicketException;
import org.ferry.service.exception.InsufficientFundsException;
import org.ferry.service.exception.InvalidEmailException;
import org.ferry.service.exception.InvalidPromoCodeException;
import org.ferry.service.exception.InvalidTicketException;
import org.ferry.service.exception.PromoCodeExpiredException;
import org.ferry.service.exception.TicketNotFoundException;
import org.ferry.service.model.CorporateTicket;
import org.ferry.service.model.FerryTicket;
import org.ferry.service.model.Option;
import org.ferry.service.model.PassengerTicket;
import org.ferry.service.model.PromoCode;
import org.ferry.service.service.impl.EmailNotification;

public class Main {
    public static void main(String[] args) {
        System.out.println("=== FerryService: ЛР3 ч.1 — коллекции и исключения ===");
        LocalDate today = LocalDate.of(2026, 12, 10);

        Option carDeck = new Option("Место на автопалубе", 1500.0);
        Option cabin = new Option("Каюта", 2000.0);
        Option meal = new Option("Питание", 600.0);
        Option wifi = new Option("Wi-Fi на борту", 200.0);
        PromoCode sea10 = new PromoCode("SEA10", 10.0, LocalDate.of(2026, 12, 31));

        FerryTerminal terminal = new FerryTerminal(new EmailNotification());

        // Наполняем «базу данных» тремя клиентами, у каждого — СПИСОК опций
        try {
            FerryTicket ivan = new PassengerTicket("Иван Петров", 1200.0, FerryTicket.TARIFF_CAR, 10000.0);
            ivan.addOption(carDeck);
            ivan.addOption(meal);
            ivan.applyPromo(sea10, today);
            terminal.registerTicket("ivan@mail.ru", ivan);

            FerryTicket maria = new PassengerTicket("Мария Соколова", 1200.0, FerryTicket.TARIFF_PEDESTRIAN, 3000.0);
            maria.addOption(cabin);
            maria.addOption(wifi);
            terminal.registerTicket("maria@yandex.ru", maria);

            FerryTicket corp = new CorporateTicket("ООО «ТехноПром»", 1200.0, FerryTicket.TARIFF_MOTORCYCLE, 20000.0, 5);
            corp.addOption(meal);
            corp.addOption(wifi);
            terminal.registerTicket("finance@technoprom.ru", corp);
        } catch (DuplicateTicketException | PromoCodeExpiredException e) {
            System.out.println("[ОШИБКА РЕГИСТРАЦИИ] " + e.getMessage());
        }
        System.out.println("Клиентов в базе: " + terminal.getClientsCount());

        // Сценарий 1 (успех): оплата существующего клиента
        System.out.println("\n--- Сценарий 1: успешная оплата ---");
        try {
            terminal.processPaymentByEmail("ivan@mail.ru");
            terminal.processPaymentByEmail("finance@technoprom.ru");
        } catch (TicketNotFoundException | InsufficientFundsException e) {
            System.out.println("[ОШИБКА ОПЛАТЫ] " + e.getMessage());
        }

        // Сценарий 2 (проверяемое): оплата несуществующего Email
        System.out.println("\n--- Сценарий 2: несуществующий Email (checked) ---");
        try {
            terminal.processPaymentByEmail("fake@mail.com");
        } catch (TicketNotFoundException e) {
            System.out.println("[ПЕРЕХВАЧЕНО] " + e.getMessage());
        } catch (InsufficientFundsException e) {
            System.out.println("[ПЕРЕХВАЧЕНО] " + e.getMessage());
        } finally {
            System.out.println("[finally] Программа не упала и продолжает работу.");
        }

        // Сценарий 3 (непроверяемое): билет с отрицательной ценой
        System.out.println("\n--- Сценарий 3: отрицательная цена (unchecked) ---");
        try {
            new PassengerTicket("Ольга Кузнецова", -50.0, FerryTicket.TARIFF_PEDESTRIAN, 1000.0);
        } catch (InvalidTicketException e) {
            System.out.println("[ПЕРЕХВАЧЕНО] " + e.getMessage());
        }

        // Дополнительные исключения
        System.out.println("\n--- Дополнительные проверки ---");
        try {
            terminal.registerTicket("ivan@mail.ru",
                    new PassengerTicket("Иван Двойник", 1200.0, FerryTicket.TARIFF_CAR, 5000.0));
        } catch (DuplicateTicketException e) {
            System.out.println("[DuplicateTicket] " + e.getMessage());
        }
        try {
            terminal.registerTicket("romashka.ru",
                    new PassengerTicket("ООО «Ромашка»", 1000.0, FerryTicket.TARIFF_CAR, 5000.0));
        } catch (InvalidEmailException | DuplicateTicketException e) {
            System.out.println("[InvalidEmail] " + e.getMessage());
        }
        try {
            new PromoCode("SUMMER 2026", 15.0, LocalDate.of(2026, 8, 31));
        } catch (InvalidPromoCodeException e) {
            System.out.println("[InvalidPromoCode] " + e.getMessage());
        }
        try {
            PromoCode summer = new PromoCode("SUMMER26", 15.0, LocalDate.of(2026, 8, 31));
            new PassengerTicket("Пётр Иванов", 1200.0, FerryTicket.TARIFF_CAR, 5000.0).applyPromo(summer, today);
        } catch (PromoCodeExpiredException e) {
            System.out.println("[PromoCodeExpired] " + e.getMessage());
        }
        try {
            terminal.processPaymentByEmail("maria@yandex.ru");
        } catch (InsufficientFundsException | TicketNotFoundException e) {
            System.out.println("[InsufficientFunds] " + e.getMessage());
        }
        try {
            new PassengerTicket("Тест", 1000.0, FerryTicket.TARIFF_CAR, 0).addOption(null);
        } catch (IllegalArgumentException e) {
            System.out.println("[IllegalArgument] " + e.getMessage());
        }

        FerryTerminal.printGlobalStats();
    }
}
