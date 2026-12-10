package org.ferry.service.model;

import java.util.List;
import lombok.Builder;
import lombok.Getter;
import lombok.Singular;
import lombok.ToString;
import org.ferry.service.exception.InvalidTicketException;

/**
 * Корпоративный билет: (база × тариф + опции) на сотрудника × число сотрудников, затем скидка.
 */
@Getter
@ToString(callSuper = true)
public class CorporateTicket extends FerryTicket {
    private final int employeesCount;

    @Builder
    public CorporateTicket(String ownerName, double basePrice, String tariff, double balance,
                           @Singular List<Option> options, int employeesCount) {
        super(ownerName, basePrice, tariff, balance, options);
        if (employeesCount < 1) {
            throw new InvalidTicketException("Сотрудников должно быть не меньше 1, а передано: " + employeesCount);
        }
        this.employeesCount = employeesCount;
    }

    @Override
    public double calculateFinalPrice() {
        double pricePerEmployee = getBasePrice() * getTariffMultiplier();
        for (Option option : getOptions()) {
            pricePerEmployee += option.getPrice();
        }
        return applyDiscount(pricePerEmployee * employeesCount);
    }

    @Override
    public String getClientType() {
        return "Юр. лицо, сотрудников: " + employeesCount;
    }
}
