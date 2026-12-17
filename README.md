# Salon Service

Консольное приложение для управления салоном красоты: клиенты, мастера,
записи и услуги внутри записей.

## Запуск

### Через Docker (рекомендуется)

```bash
docker compose up --build
```

Команда собирает приложение, поднимает PostgreSQL 16, накатывает миграции и открывает консольное меню.
- Выход из меню: выберите `exit` в главном меню.
- Остановка контейнеров: `docker compose down` (данные сохраняются в томе).
- Полный сброс базы: `docker compose down -v`.

### Локально (без Docker)

1. Поднимите только базу данных:
```bash
docker compose up -d db
```
2. Создайте файл `.env` в корне проекта (пример есть в `.env.example`):
```
DB_URL=jdbc:postgresql://localhost:5433/salonService
DB_USER=salonService
DB_PASSWORD=salonService
DB_MAX_POOL_SIZE=10
```
3. Запустите приложение:
```bash
./gradlew run        # Linux / macOS
gradlew.bat run      # Windows
```

## Тесты

```bash
./gradlew test
```

- Юнит-тесты (моки) проверяют бизнес-логику без базы.
- Интеграционные тесты (Testcontainers) проверяют JDBC-репозитории, транзакции и каскадные удаления на реальном PostgreSQL (требуется запущенный Docker).

## Стек

- Java 17, Gradle (wrapper), JUnit 5, Mockito
- PostgreSQL 16 (через Docker)
- Liquibase (миграции схемы БД)
- HikariCP (пул соединений) / PGSimpleDataSource
- Testcontainers (интеграционные тесты)

## База данных

Миграции находятся в `src/main/resources/db/changelog`.

Схема включает 4 таблицы с настроенными внешними ключами (`ON DELETE CASCADE`):

- `clients`
- `masters`
- `appointments` (зависит от clients и masters)
- `appointment_items` (зависит от appointments)

## Архитектура

```
ui → facade → service → repository → domain
```

```
vsu.cs
├── domain/          сущности, Identifiable, AppointmentStatus
├── repository/      интерфейсы Repository<T, ID> + специфичные
│   └── impl/
│       ├── inmemory/ InMemory* реализации (Map + AtomicLong)
│       └── jdbc/     Jdbc* реализации (SQL, транзакции)
├── service/         бизнес-логика: валидация, бизнес-правила
├── facade/          ClientFacade, MasterFacade, AppointmentFacade
├── dto/
│   ├── request/     CreateClientRequest, AddItemRequest, ...
│   ├── response/    ClientResponse, AppointmentResponse, ...
│   └── DtoMapper    domain ↔ response
├── db/
│   ├── datasource/  DataSourceFactory, Hikari и Simple реализации
│   ├── migration/   DatabaseMigrator (Liquibase)
│   └── transaction/ JdbcUtils (управление транзакциями), SqlFunction/Action
├── config/          DatabaseConfig, EnvironmentConfigReader (.env)
├── ui/              ConsoleApp, Menu, *Controller, ConsoleIO
├── exception/       EntityNotFound, Validation, InvalidState, RepositoryException
├── AppFactory       composition root (собирает граф для InMemory и JDBC)
└── Main             точка входа
```

Сборка зависимостей — в `AppFactory` (единственный composition root).
