package org.ferry.service.model;

import java.util.List;
import lombok.Builder;
import lombok.Singular;
import lombok.ToString;

/**
 * Билет физлица. @Builder на конструкторе: билдер проходит через super(...), поэтому проверки сохраняются.
 */
@ToString(callSuper = true)
public class PassengerTicket extends FerryTicket {

    @Builder
    public PassengerTicket(String ownerName, double basePrice, String tariff, double balance,
                           @Singular List<Option> options) {
        super(ownerName, basePrice, tariff, balance, options);
    }

    @Override
    public double calculateFinalPrice() {
        double price = getBasePrice() * getTariffMultiplier();
        for (Option option : getOptions()) {
            price += option.getPrice();
        }
        return applyDiscount(price);
    }

    @Override
    public String getClientType() {
        return "Физ. лицо";
    }
}
