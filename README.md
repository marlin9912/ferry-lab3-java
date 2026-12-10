# Лабораторная работа 3 — Вариант 14 «Билеты на паром» (FerryService)

Maven-проект на Java 17. Две части:

| Папка | Что внутри |
|---|---|
| `part1/FerryService` | Maven, `ArrayList` / `HashMap`, 7 собственных исключений, `try-catch-finally` |
| `part2/FerryService` | Lombok, Datafaker (50 клиентов), Stream API, JUnit 5 (12 тестов), исполняемый jar (maven-shade-plugin) |

## Запуск

```bash
cd part1/FerryService && mvn clean package && java -jar target/ferry-service-1.0.jar
```

```bash
cd part2/FerryService && mvn clean test && mvn package && java -jar target/ferry-service-1.0.jar
```

## Исключения

| Класс | Тип | Когда |
|---|---|---|
| `InvalidTicketException` | unchecked | цена ≤ 0, пустое имя, неизвестный тариф |
| `InvalidPromoCodeException` | unchecked | код пустой / с пробелами, скидка вне 1–100% |
| `InvalidEmailException` | unchecked | Email не прошёл проверку регуляркой |
| `TicketNotFoundException` | checked | оплата / поиск несуществующего Email |
| `DuplicateTicketException` | checked | Email уже есть в `HashMap` |
| `PromoCodeExpiredException` | checked | срок промокода истёк |
| `InsufficientFundsException` | checked | на балансе не хватает денег |
