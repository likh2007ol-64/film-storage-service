# Films Service (Kinopoisk)

Сервис для хранения информации о фильмах с последующей интеграцией с Kinopoisk API.

## Run & Operate

- Workflow **"Films Service"** — запускает `cd films-service && mvn -q spring-boot:run` (порт 8080)
- `cd films-service && mvn clean package -DskipTests` — сборка проекта
- Required env (используются как значения по умолчанию, можно переопределить): `PGHOST`, `PGPORT`, `PGDATABASE`, `PGUSER`, `PGPASSWORD` — либо просто отредактируйте `films-service/src/main/resources/application.properties`

## Stack

- Java 17, Spring Boot 3.3.4, Maven
- Spring Web, Spring Data JPA, Spring Mail, Spring Validation, Lombok
- DB: PostgreSQL
- Миграции: Flyway (`src/main/resources/db/migration`)
- Отчёты: OpenCSV (CSV), Jackson XML (XML)

## Where things live

- `films-service/` — корень Java/Maven проекта (отдельный от pnpm-воркспейса в корне репозитория — это Node.js шаблон, не используется этим этапом проекта)
- `films-service/src/main/resources/application.properties` — настройки подключения к БД и SMTP (шаблонные значения/плейсхолдеры, замените на свои)
- `films-service/src/main/resources/db/migration/V1__create_films_table.sql` — миграция, создающая таблицу `films`
- `films-service/src/main/java/com/kinopoisk/filmsservice/FilmsServiceApplication.java` — точка входа Spring Boot приложения
- `entity/Film.java`, `repository/FilmRepository.java`, `specification/FilmSpecification.java` — модель данных и динамические фильтры поиска
- `service/KinopoiskService.java` — интеграция с Kinopoisk API (ключ опционален)
- `service/FilmService.java` — поиск фильмов (фильтрация/пагинация/сортировка)
- `service/ReportService.java` — генерация CSV/XML отчётов
- `service/EmailService.java` — отправка отчётов по email (SMTP опционален)
- `controller/FilmController.java` — `POST /api/v2/films` (синхронизация с Kinopoisk), `GET /api/films` (поиск)
- `controller/ReportController.java` — `GET /api/reports?format=csv|xml` (скачивание отчёта)
- `controller/EmailController.java` — `POST /api/reports/send?email=...&format=...` (отправка отчёта на почту)

## Architecture decisions

- Проект собран как отдельный Maven-модуль `films-service/` вне pnpm workspace, так как основной шаблон репозитория — Node.js/TypeScript, а сервис по требованию — Java/Spring Boot.
- Схемой БД управляет Flyway (`spring.jpa.hibernate.ddl-auto=validate`) — Hibernate не создаёт и не меняет таблицы автоматически.
- Таблица `films`: `id` (PK), `film_id` (уникальный внешний ID из Kinopoisk), `film_name`, `year`, `rating`, `description`.
- Все внешние секреты (Kinopoisk API key, SMTP username/password) опциональны — приложение стартует и работает без них; отсутствующая интеграция просто возвращает понятную ошибку (пустой список / 503) вместо падения.

## Product

Проект завершён (этапы 1–5): Spring Boot + PostgreSQL + Flyway база, интеграция с Kinopoisk API (POST `/api/v2/films`), поиск фильмов с фильтрацией/пагинацией/сортировкой (GET `/api/films`), генерация отчётов CSV/XML (GET `/api/reports`), отправка отчётов по email (POST `/api/reports/send`). Все секреты опциональны — сервис готов к передаче заказчику: он подставляет свои `KINOPOISK_API_KEY`/`MAIL_HOST`/`MAIL_USERNAME`/`MAIL_PASSWORD` через переменные окружения и получает полностью рабочий сервис без изменения кода.

## User preferences

- Пользователь пишет на русском языке — отвечать на русском.
- Стек фиксирован: Spring Boot 3.x, Java 17, PostgreSQL, Flyway, Spring Data JPA, Lombok, Spring Web.

## Gotchas

- В `application.properties` используются плейсхолдеры `${PGHOST:localhost}` и т.д. — если переменные окружения не заданы, используются дефолтные шаблонные значения (`localhost`, `postgres`/`postgres`, `films_db`). Замените на реальные данные вашей БД.
- После изменений в Java-коде или миграциях перезапустите workflow "Films Service", чтобы увидеть изменения.
- SMTP (`MAIL_HOST`/`MAIL_USERNAME`/`MAIL_PASSWORD`) и `KINOPOISK_API_KEY` опциональны: без них приложение стартует нормально, но `POST /api/reports/send` вернёт `503`, а синхронизация с Kinopoisk будет возвращать пустой список.

## Pointers

- См. skill `pnpm-workspace` — это описание относится только к остальной части монорепозитория (например, `artifacts/api-server`), не к `films-service/`.
