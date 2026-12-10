package org.ferry.service.model;

/**
 * Билет физического лица: база × тариф + все опции, затем скидка.
 */
public class PassengerTicket extends FerryTicket {

    public PassengerTicket(String passengerName, double basePrice, String tariff, double balance) {
        super(passengerName, basePrice, tariff, balance);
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
