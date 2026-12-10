package org.ferry.service.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalDate;
import java.util.List;
import org.ferry.service.exception.InvalidPromoCodeException;
import org.ferry.service.exception.InvalidTicketException;
import org.ferry.service.exception.PromoCodeExpiredException;
import org.junit.jupiter.api.Test;

class FerryTicketTest {
    private static final LocalDate TODAY = LocalDate.of(2026, 12, 10);

    @Test
    void passengerPriceIncludesTariffOptionsAndPromo() throws PromoCodeExpiredException {
        // Arrange
        FerryTicket ticket = PassengerTicket.builder()
                .ownerName("Иван").basePrice(1000.0).tariff("CAR").balance(10000.0)
                .option(new Option("Место на автопалубе", 500.0))
                .option(new Option("Питание", 300.0))
                .build();
        ticket.applyPromo(new PromoCode("SEA10", 10.0, LocalDate.of(2026, 12, 31)), TODAY);
        // Act
        double price = ticket.calculateFinalPrice();
        // Assert: (1000 * 3.5 + 500 + 300) * 0.9 = 3870
        assertEquals(3870.0, price, 0.001);
    }

    @Test
    void corporatePriceMultipliesByEmployees() {
        // Arrange
        FerryTicket ticket = CorporateTicket.builder()
                .ownerName("ООО Тест").basePrice(1000.0).tariff("MOTORCYCLE").balance(50000.0)
                .options(List.of(new Option("Wi-Fi", 200.0)))
                .employeesCount(5)
                .build();
        // Act
        double price = ticket.calculateFinalPrice();
        // Assert: (1000 * 2 + 200) * 5 = 11000
        assertEquals(11000.0, price, 0.001);
    }

    @Test
    void negativePriceThrowsInvalidTicketException() {
        // Arrange + Act + Assert
        assertThrows(InvalidTicketException.class,
                () -> PassengerTicket.builder().ownerName("Ольга").basePrice(-50.0).tariff("CAR").build());
    }

    @Test
    void expiredPromoThrowsPromoCodeExpiredException() {
        // Arrange
        FerryTicket ticket = PassengerTicket.builder().ownerName("Пётр").basePrice(1000.0).tariff("CAR").build();
        PromoCode summer = new PromoCode("SUMMER26", 15.0, LocalDate.of(2026, 8, 31));
        // Act + Assert
        assertThrows(PromoCodeExpiredException.class, () -> ticket.applyPromo(summer, TODAY));
    }

    @Test
    void promoWithSpacesThrowsInvalidPromoCodeException() {
        assertThrows(InvalidPromoCodeException.class,
                () -> new PromoCode("SUMMER 2026", 15.0, TODAY));
    }
}
