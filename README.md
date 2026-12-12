# Salon Service

Консольное приложение для управления салоном красоты: клиенты, мастера,
записи и услуги внутри записей.

## Запуск

```bash
./gradlew run        # Linux / macOS
gradlew.bat run      # Windows
```

## Тесты

```bash
./gradlew test
```

## Стек

- Java 17, Gradle (wrapper), JUnit 5
- In-memory хранение (`Map`), без БД и внешних зависимостей

## Архитектура

```
ui → facade → service → repository → domain
```

```
vsu.cs
├── domain/          сущности, Identifiable, AppointmentStatus, константы
├── repository/      интерфейсы Repository<T, ID> + специфичные
│   └── impl/        InMemory* реализации (Map + AtomicLong)
├── service/         бизнес-логика: валидация, каскады, пересчёт total
├── facade/          тонкие фасады над сервисами
├── dto/
│   ├── request/     CreateClientRequest, AddItemRequest, ...
│   ├── response/    ClientResponse, AppointmentResponse, ...
│   └── DtoMapper    domain ↔ response
├── ui/              ConsoleApp, *Controller, ConsoleIO, Menu
├── exception/       EntityNotFound, Validation, InvalidState
├── AppFactory       composition root
└── Main             точка входа
```

Сборка зависимостей — в `AppFactory`.
