# Films Service (Kinopoisk)

Сервис для хранения и поиска информации о фильмах с интеграцией Kinopoisk API.

## Стек

- Java 17, Spring Boot 3.3.4, Maven
- PostgreSQL 15, Flyway (миграции)
- Spring Web, Spring Data JPA, Spring Mail, Lombok
- Отчёты: CSV (OpenCSV), XML (Jackson)

---

## Настройка переменных окружения

Создайте в корневой папке проекта файл `.env` (без расширения) и вставьте в него следующий текст:

```env
KINOPOISK_API_KEY=ваш_ключ_здесь
MAIL_HOST=smtp.rambler.ru
MAIL_PORT=587
MAIL_USERNAME=ваш_логин@rambler.ru
MAIL_PASSWORD=ваш_пароль_здесь
```

Замените значения на свои реальные данные:

- **`KINOPOISK_API_KEY`** — получите на [kinopoiskapiunofficial.tech](https://kinopoiskapiunofficial.tech) после регистрации.
- **`MAIL_HOST`** — SMTP-сервер вашего почтового провайдера (например, `smtp.gmail.com` или `smtp.rambler.ru`).
- **`MAIL_PORT`** — обычно `587` (или `465` для SSL).
- **`MAIL_USERNAME`** — ваш полный email-адрес.
- **`MAIL_PASSWORD`** — пароль от почты (для Gmail используйте пароль приложения).

Сохраните файл. Теперь сервис будет использовать эти настройки при запуске.

---

## Быстрый запуск (через Docker)

1. **Установите [Docker Desktop](https://www.docker.com/products/docker-desktop/).**

2. **Клонируйте репозиторий:**

   ```bash
   git clone https://github.com/likh2007ol-64/film-storage-service.git
   cd film-storage-service
   ```

3. **Создайте файл `.env` и заполните его секретами** (см. раздел «Настройка переменных окружения» выше).

4. **Запустите сервис одной командой:**

   ```bash
   docker-compose up -d
   ```

   Docker автоматически поднимет два контейнера: **PostgreSQL** и **films-service**.

5. **Проверьте работу:**

   [http://localhost:8080/api/films?page=0&size=5](http://localhost:8080/api/films?page=0&size=5)

6. **Остановите сервис:**

   ```bash
   docker-compose down
   ```

---

## API — примеры запросов

### Синхронизация фильмов с Kinopoisk

```
POST /api/v2/films?page=1&limit=10
```

Загружает фильмы из Kinopoisk API и сохраняет новые в БД.

### Поиск фильмов

```
GET /api/films
GET /api/films?filmName=Матрица&sortBy=rating&sortDir=desc
GET /api/films?year=1999&ratingFrom=8.0&ratingTo=10.0&page=0&size=5
```

Параметры: `filmName`, `year`, `ratingFrom`, `ratingTo`, `page` (от 0), `size`, `sortBy` (id / filmId / filmName / year / rating), `sortDir` (asc / desc).

### Скачать отчёт

```
GET /api/reports?format=csv
GET /api/reports?format=xml
```

### Отправить отчёт на email

```
POST /api/reports/send?email=you@example.com&format=csv
POST /api/reports/send?email=you@example.com&format=xml
```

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
.env                    — ваши реальные секреты (не коммитится в Git)
```
