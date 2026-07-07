# Films Service (Kinopoisk)

Сервис для хранения и поиска информации о фильмах с интеграцией Kinopoisk API.

## Стек

- Java 17, Spring Boot 3.3.4, Maven
- PostgreSQL 15, Flyway (миграции)
- Spring Web, Spring Data JPA, Spring Mail, Lombok
- Отчёты: CSV (OpenCSV), XML (Jackson)

---

## Быстрый запуск через Docker

### 1. Клонировать репозиторий

```bash
git clone <ваш-репозиторий>
cd <папка-проекта>
```

### 2. Создать файл `.env` на основе примера

```bash
cp .env.example .env
```

Откройте `.env` и заполните реальными значениями:

```env
POSTGRES_DB=films_db
POSTGRES_USER=postgres
POSTGRES_PASSWORD=postgres

KINOPOISK_API_KEY=ваш_ключ_kinopoisk

MAIL_HOST=smtp.rambler.ru
MAIL_PORT=587
MAIL_USERNAME=ваш_логин@rambler.ru
MAIL_PASSWORD=ваш_пароль
```

### 3. Собрать JAR-файл

```bash
cd films-service
mvn clean package -DskipTests
cd ..
```

### 4. Запустить сервис

```bash
docker-compose up -d
```

Docker поднимет два контейнера: **PostgreSQL** и **films-service** (порт 8080).

### 5. Проверить работу

```bash
curl http://localhost:8080/api/films?page=0&size=5
```

Или откройте в браузере: [http://localhost:8080/api/films?page=0&size=5](http://localhost:8080/api/films?page=0&size=5)

### 6. Остановить сервис

```bash
docker-compose down
```

Чтобы также удалить данные БД:

```bash
docker-compose down -v
```

---

## API — примеры запросов

### Синхронизация фильмов с Kinopoisk

```bash
POST /api/v2/films?page=1&limit=10
```

Загружает фильмы из Kinopoisk API и сохраняет новые в БД.

### Поиск фильмов

```bash
GET /api/films
GET /api/films?filmName=Матрица&sortBy=rating&sortDir=desc
GET /api/films?year=1999&ratingFrom=8.0&ratingTo=10.0&page=0&size=5
```

Параметры: `filmName`, `year`, `ratingFrom`, `ratingTo`, `page` (от 0), `size`, `sortBy` (id/filmId/filmName/year/rating), `sortDir` (asc/desc).

### Скачать отчёт

```bash
GET /api/reports?format=csv
GET /api/reports?format=xml
```

### Отправить отчёт на email

```bash
POST /api/reports/send?email=you@example.com&format=csv
POST /api/reports/send?email=you@example.com&format=xml
```

---

## Переменные окружения

| Переменная          | Описание                        | По умолчанию  |
|---------------------|---------------------------------|---------------|
| `POSTGRES_DB`       | Имя базы данных                 | `films_db`    |
| `POSTGRES_USER`     | Пользователь PostgreSQL         | `postgres`    |
| `POSTGRES_PASSWORD` | Пароль PostgreSQL               | `postgres`    |
| `KINOPOISK_API_KEY` | Ключ API Kinopoisk              | —             |
| `MAIL_HOST`         | SMTP-хост                       | —             |
| `MAIL_PORT`         | SMTP-порт                       | `587`         |
| `MAIL_USERNAME`     | Логин SMTP                      | —             |
| `MAIL_PASSWORD`     | Пароль SMTP                     | —             |

> `KINOPOISK_API_KEY` и SMTP-параметры опциональны: сервис стартует без них, но соответствующие эндпоинты вернут ошибку.

---

## Структура проекта

```
films-service/          — Java/Maven проект (Spring Boot)
├── src/
│   ├── main/java/      — исходный код
│   └── main/resources/
│       ├── application.properties
│       └── db/migration/  — Flyway-миграции
Dockerfile              — сборка Docker-образа
docker-compose.yml      — оркестрация (app + PostgreSQL)
.env.example            — шаблон переменных окружения
```
