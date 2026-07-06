# Films Service (Kinopoisk)

Сервис для хранения информации о фильмах с последующей интеграцией с Kinopoisk API.

## Run & Operate

- Workflow **"Films Service"** — запускает `cd films-service && mvn -q spring-boot:run` (порт 8080)
- `cd films-service && mvn clean package -DskipTests` — сборка проекта
- Required env (используются как значения по умолчанию, можно переопределить): `PGHOST`, `PGPORT`, `PGDATABASE`, `PGUSER`, `PGPASSWORD` — либо просто отредактируйте `films-service/src/main/resources/application.properties`

## Stack

- Java 17, Spring Boot 3.3.4, Maven
- Spring Web, Spring Data JPA, Lombok
- DB: PostgreSQL
- Миграции: Flyway (`src/main/resources/db/migration`)

## Where things live

- `films-service/` — корень Java/Maven проекта (отдельный от pnpm-воркспейса в корне репозитория — это Node.js шаблон, не используется этим этапом проекта)
- `films-service/src/main/resources/application.properties` — настройки подключения к БД (шаблонные значения, замените на свои)
- `films-service/src/main/resources/db/migration/V1__create_films_table.sql` — миграция, создающая таблицу `films`
- `films-service/src/main/java/com/kinopoisk/filmsservice/FilmsServiceApplication.java` — точка входа Spring Boot приложения

## Architecture decisions

- Проект собран как отдельный Maven-модуль `films-service/` вне pnpm workspace, так как основной шаблон репозитория — Node.js/TypeScript, а сервис по требованию — Java/Spring Boot.
- Схемой БД управляет Flyway (`spring.jpa.hibernate.ddl-auto=validate`) — Hibernate не создаёт и не меняет таблицы автоматически.
- Таблица `films`: `id` (PK), `film_id` (уникальный внешний ID из Kinopoisk), `film_name`, `year`, `rating`, `description`.

## Product

Этап 1 (текущий): базовый Spring Boot проект с подключением к PostgreSQL и миграцией Flyway для таблицы `films`. Следующие этапы: интеграция с Kinopoisk API, REST-контроллеры, отчёты, email-уведомления.

## User preferences

- Пользователь пишет на русском языке — отвечать на русском.
- Стек фиксирован: Spring Boot 3.x, Java 17, PostgreSQL, Flyway, Spring Data JPA, Lombok, Spring Web.

## Gotchas

- В `application.properties` используются плейсхолдеры `${PGHOST:localhost}` и т.д. — если переменные окружения не заданы, используются дефолтные шаблонные значения (`localhost`, `postgres`/`postgres`, `films_db`). Замените на реальные данные вашей БД.
- После изменений в Java-коде или миграциях перезапустите workflow "Films Service", чтобы увидеть изменения.

## Pointers

- См. skill `pnpm-workspace` — это описание относится только к остальной части монорепозитория (например, `artifacts/api-server`), не к `films-service/`.
