# Доска объявлений — единое приложение (Spring Boot + Thymeleaf)

Дипломный проект: **одно** Spring Boot приложение, которое одновременно отдаёт
REST API (полностью по OpenAPI-спецификации) **и** содержит собственный
веб-интерфейс на сервере (Thymeleaf) — отдельный фронтенд не нужен.

## Используемые технологии и библиотеки

- **Java 17**
- **Spring Boot 3.2** (`spring-boot-starter-web`, `spring-boot-starter-data-jpa`, `spring-boot-starter-security`, `spring-boot-starter-validation`, `spring-boot-starter-thymeleaf`)
- **Thymeleaf** + `thymeleaf-extras-springsecurity6` — серверный рендеринг HTML-страниц с учётом ролей (`sec:authorize`)
- **Spring Security** — два независимых filter chain (см. ниже)
- **Spring Data JPA** — доступ к данным через репозитории с именованными методами (без нативных SQL/JPQL-запросов)
- **PostgreSQL** — основная база данных
- **Liquibase** — версионирование и миграции схемы БД (`src/main/resources/db/changelog`)
- **Lombok**, **springdoc-openapi** (Swagger UI), **JUnit 5 + Mockito**, **Maven**

## Два "входа" в одном приложении

| | REST API | Веб-интерфейс |
|---|---|---|
| Пути | `/login`, `/register`, `/ads/**`, `/users/**`, `/images/**` | `/app/**` |
| Авторизация | HTTP Basic Auth, без сессий | Форма входа (`/app/login`), сессия |
| Кто использует | Swagger UI, Postman, автотесты по критериям | Человек в браузере |
| Формат ответа | JSON по OpenAPI-схемам | HTML-страницы (Thymeleaf) |

Оба входа смотрят в одну и ту же таблицу пользователей и один и тот же сервисный слой
(`AdService`, `CommentService`, `UserService`, `AuthService`) — то есть объявление,
созданное через REST, тут же видно в веб-интерфейсе, и наоборот.

## Карта веб-интерфейса (`/app/**`)

| Страница | Доступ |
|---|---|
| `/app/ads` | список объявлений — без авторизации |
| `/app/ads/{id}` | карточка объявления — без авторизации; комментарии видны только авторизованным |
| `/app/login`, `/app/register` | без авторизации |
| `/app/ads/new` | подать объявление — только авторизованным |
| `/app/my-ads` | мои объявления (только свои!) — только авторизованным |
| `/app/ads/{id}/edit` | редактирование — только автор объявления либо ADMIN |
| `/app/profile` | профиль, смена пароля, аватар — только авторизованным |

Демо-доступ (создаётся Liquibase-миграцией при первом запуске):

| email | пароль | роль |
|---|---|---|
| `admin@board.ru` | `admin123` | ADMIN |
| `user@board.ru` | `user1234` | USER |

## Архитектура

```
controller/   — REST-контроллеры (JSON, точно по OpenAPI-спецификации)
web/          — веб-контроллеры (HTML-страницы Thymeleaf, /app/**)
service/      — бизнес-логика (общая для REST и веб-слоя)
repository/   — Spring Data JPA репозитории
entity/       — JPA-сущности (таблицы БД)
dto/          — объекты передачи данных, соответствуют схемам OpenAPI-спецификации
mapper/       — преобразование Entity <-> DTO
exception/    — доменные исключения + единый GlobalExceptionHandler (для REST)
config/       — SecurityConfig (2 filter chain), CORS, Swagger
templates/    — HTML-шаблоны Thymeleaf
static/css/   — стили веб-интерфейса
```



Модель данных: `User` 1—N `Ad` (объявления), `Ad` 1—N `Comment` (комментарии),
`User` 1—N `Comment` (как автор комментария). Все связи через `@ManyToOne`/FK в БД.

## Функциональность

| Функция | Доступ |
|---|---|
| Регистрация (`POST /register`) | без авторизации |
| Логин (`POST /login`) | без авторизации |
| Просмотр списка/одного объявления (`GET /ads`, `GET /ads/{id}`) | без авторизации |
| Получение/обновление своего профиля (`GET /users/me`, `PATCH /users/me`) | USER, ADMIN |
| Смена пароля (`POST /users/set_password`) | USER, ADMIN |
| Создание объявления (`POST /ads`) | USER, ADMIN |
| Редактирование/удаление объявления | автор объявления **или** ADMIN |
| Список объявлений текущего пользователя (`GET /ads/me`) | USER, ADMIN (видит только свои) |
| Просмотр/создание комментариев (`GET/POST /ads/{id}/comments`) | USER, ADMIN |
| Редактирование/удаление комментария | автор комментария **или** ADMIN |
| Сохранение/получение картинок (объявлений и аватаров) | картинки хранятся на диске, путь — в БД |

Полное соответствие методов и кодов ответов — в `src/main/resources/openapi/ads.yaml`.
DTO в пакете `ru.skypro.homework.dto` 1:1 повторяют поля и типы схем этой спецификации.

## Запуск проекта

1. Поднимите PostgreSQL и создайте базу:
   ```sql
   CREATE DATABASE ads_board;
   ```
2. Проверьте/поправьте параметры подключения в `src/main/resources/application.yml`
   (по умолчанию: `localhost:5432/ads_board`, `postgres`/`postgres`).
3. Соберите и запустите:
   ```bash
   mvn clean install
   mvn spring-boot:run
   ```
   При старте Liquibase сам создаст таблицы и добавит двух демо-пользователей:

   | email | пароль | роль |
   |---|---|---|
   | `admin@board.ru` | `admin123` | ADMIN |
   | `user@board.ru` | `user1234` | USER |

4. Swagger UI (REST API): `http://localhost:8080/swagger-ui.html`
5. **Веб-интерфейс**: `http://localhost:8080/` (перенаправит на `http://localhost:8080/app/ads`)
6. Картинки сохраняются в каталог `./images` (настраивается свойством `app.images.dir`)
   и отдаются по адресу `GET /images/{fileName}`.
7. Если всё же нужен отдельный React-фронтенд — CORS для `localhost:3000` уже настроен в `SecurityConfig`
   (актуально только для REST-цепочки, веб-страницы `/app/**` в нём не нуждаются).

## Тесты

```bash
mvn test
```

Покрыты unit-тестами (Mockito, без поднятия Spring-контекста):
- `AuthServiceImplTest` — регистрация, логин (верный/неверный пароль, занятый email)
- `AdServiceImplTest` — система доступов к объявлениям (владелец/админ/чужой), `GET /ads/me`
- `CommentServiceImplTest` — система доступов к комментариям, целостность связи комментарий↔объявление

