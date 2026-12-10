package org.ferry.service.billing;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.ferry.service.exception.DuplicateTicketException;
import org.ferry.service.exception.InsufficientFundsException;
import org.ferry.service.exception.InvalidEmailException;
import org.ferry.service.exception.TicketNotFoundException;
import org.ferry.service.model.FerryTicket;
import org.ferry.service.model.PassengerTicket;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class FerryTerminalTest {
    private FerryTerminal terminal;

    @BeforeEach
    void setUp() throws DuplicateTicketException {
        // Arrange: «пустой» сервис уведомлений (лямбда) и три известных билета
        terminal = new FerryTerminal((message, recipient) -> { });
        terminal.registerTicket("a@mail.ru", ticket("Анна", 1000.0, "PEDESTRIAN", 5000.0));   // 1000
        terminal.registerTicket("b@mail.ru", ticket("Борис", 1000.0, "MOTORCYCLE", 5000.0));  // 2000
        terminal.registerTicket("c@mail.ru", ticket("Вера", 1000.0, "CAR", 100.0));           // 3500
    }

    private static FerryTicket ticket(String name, double base, String tariff, double balance) {
        return PassengerTicket.builder().ownerName(name).basePrice(base).tariff(tariff).balance(balance).build();
    }

    @Test
    void totalRevenueSumsAllTickets() {
        assertEquals(6500.0, terminal.calculateTotalRevenue(), 0.001);
    }

    @Test
    void vipClientsAreOnlyAboveThreshold() {
        // Act
        List<FerryTicket> vip = terminal.findVipClients(1500.0);
        // Assert
        assertEquals(2, vip.size());
        assertTrue(vip.stream().allMatch(t -> t.calculateFinalPrice() > 1500.0));
    }

    @Test
    void paymentForUnknownEmailThrowsTicketNotFound() {
        assertThrows(TicketNotFoundException.class, () -> terminal.processPaymentByEmail("fake@mail.com"));
    }

    @Test
    void duplicateEmailThrowsDuplicateTicketException() {
        assertThrows(DuplicateTicketException.class,
                () -> terminal.registerTicket("A@MAIL.RU", ticket("Анна 2", 1000.0, "CAR", 0)));
    }

    @Test
    void notEnoughBalanceThrowsInsufficientFunds() {
        assertThrows(InsufficientFundsException.class, () -> terminal.processPaymentByEmail("c@mail.ru"));
    }

    @Test
    void invalidEmailThrowsInvalidEmailException() {
        assertThrows(InvalidEmailException.class,
                () -> terminal.registerTicket("romashka.ru", ticket("Ромашка", 1000.0, "CAR", 0)));
    }

    @Test
    void countAndGroupByTariff() {
        assertEquals(1, terminal.countByTariff("CAR"));
        assertEquals(3, terminal.groupByTariff().size());
    }
}
