package org.ferry.service.model;

import org.ferry.service.exception.InvalidTicketException;

/**
 * Корпоративный билет: (база × тариф + все опции) на одного сотрудника × число сотрудников, затем скидка.
 */
public class CorporateTicket extends FerryTicket {
    private final int employeesCount;

    public CorporateTicket(String companyName, double basePrice, String tariff, double balance, int employeesCount) {
        super(companyName, basePrice, tariff, balance);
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

    public int getEmployeesCount() {
        return employeesCount;
    }
}
