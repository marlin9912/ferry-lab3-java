package org.ferry.service.billing;

import java.util.List;
import java.util.Locale;
import java.util.Random;
import lombok.extern.slf4j.Slf4j;
import net.datafaker.Faker;
import org.ferry.service.exception.DuplicateTicketException;
import org.ferry.service.model.CorporateTicket;
import org.ferry.service.model.FerryTicket;
import org.ferry.service.model.Option;
import org.ferry.service.model.PassengerTicket;

/**
 * Генератор реалистичных тестовых клиентов на Datafaker.
 */
@Slf4j
public class TestDataGenerator {
    private static final List<Option> CATALOG = List.of(
            new Option("Место на автопалубе", 1500.0),
            new Option("Каюта", 2000.0),
            new Option("Питание", 600.0),
            new Option("Wi-Fi на борту", 200.0),
            new Option("Приоритетная посадка", 400.0));
    private static final List<String> TARIFFS = List.of(
            FerryTicket.TARIFF_PEDESTRIAN, FerryTicket.TARIFF_MOTORCYCLE, FerryTicket.TARIFF_CAR);

    private final Random random;
    private final Faker ruFaker;   // русские имена и названия компаний
    private final Faker enFaker;   // email-адреса латиницей

    public TestDataGenerator(long seed) {
        this.random = new Random(seed);
        this.ruFaker = new Faker(Locale.forLanguageTag("ru"), random);
        this.enFaker = new Faker(Locale.ENGLISH, random);
    }

    /** Заполнить базу терминала count уникальными клиентами. Возвращает число пропущенных дублей. */
    public int fillDatabase(FerryTerminal terminal, int count) {
        int duplicates = 0;
        while (terminal.getClientsCount() < count) {
            String email = enFaker.internet().emailAddress();
            try {
                terminal.registerTicket(email, randomTicket());
            } catch (DuplicateTicketException e) {
                duplicates++;
                log.warn("Пропущен дубль: {}", e.getMessage());
            }
        }
        return duplicates;
    }

    private FerryTicket randomTicket() {
        String tariff = TARIFFS.get(random.nextInt(TARIFFS.size()));
        double basePrice = 800 + random.nextInt(9) * 100;          // 800..1600
        double balance = 2000 + random.nextInt(40) * 500;           // 2000..21500
        List<Option> options = CATALOG.stream()
                .filter(option -> random.nextBoolean())
                .toList();
        if (random.nextInt(5) == 0) {                                 // каждый 5-й — компания
            return CorporateTicket.builder()
                    .ownerName(ruFaker.company().name())
                    .basePrice(basePrice)
                    .tariff(tariff)
                    .balance(balance * 5)
                    .options(options)
                    .employeesCount(2 + random.nextInt(9))
                    .build();
        }
        return PassengerTicket.builder()
                .ownerName(ruFaker.name().fullName())
                .basePrice(basePrice)
                .tariff(tariff)
                .balance(balance)
                .options(options)
                .build();
    }
}
