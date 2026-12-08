# ChessMentor — итоговый проект (Spring Boot)

Шахматный тренажёр: зашёл на сайт, и сразу открывается доска с задачей. Теория с иллюстрациями лежит в разделе «Теория».

## Запуск

1. PostgreSQL, база `spring`, пользователь `postgres`, пароль `postgres` (меняется в `application.properties`).
2. Выполнить `spring.sql` в базе `spring` (пересоздаёт все таблицы и добавляет тестовые данные).
   Если база уже есть и нужно сохранить пользователей, выполните `spring_content_only.sql`: он пересоздаёт только уроки, позиции, ходы и задачи.
3. `mvnw spring-boot:run` или запуск `Demo5Application` из IDE.
4. Сайт: http://localhost:8080, Swagger: http://localhost:8080/swagger-ui.html

## Тестовые аккаунты

| Логин | Пароль | Роль |
|---|---|---|
| admin | admin123 | ADMIN |
| teacher1 | teacher123 | TEACHER |
| user1 | user1234 | USER |

## Права

- USER: решает задачи, читает теорию.
- TEACHER: плюс разделы «Уроки», «Упражнения», «Позиции», «Ходы», «Категории» (создание, изменение, удаление).
- ADMIN: плюс страница «Пользователи» (смена ролей, блокировка, удаление).

## Контроллеры

Каждому REST-контроллеру в `api` соответствует контроллер страниц в `controller` (8 и 8):

| API (`/api/...`) | Страницы |
|---|---|
| AuthApiController | AuthController: вход, регистрация, «доступ запрещён» |
| CategoryApiController | CategoryController: /categories |
| ChessPositionApiController | ChessPositionController: /positions |
| ExerciseApiController | ExerciseController: /exercises |
| LessonApiController | LessonController: /lessons, /theory |
| MoveApiController | MoveController: /moves |
| PracticeApiController | PracticeController: / (тренажёр) |
| UserApiController | UserController: /admin/users |

Классы-помощники лежат отдельно: `dto` и `exception`, поэтому в `api` ровно 8 файлов.

## Как это работает

- Задача = упражнение + позиция (FEN). Пользователь ходит фигурой на доске, ход отправляется на `/api/practice/exercises/{id}/check`.
- Сервер сравнивает ход с решением, за первое верное решение начисляет рейтинг (10, 20 или 30).
- Пояснения к ходам берутся из таблицы `Move`.
- В лекциях используется поле `Lesson_Content`: текст и диаграммы вида `[board: FEN | e2e4 | подпись]`. `Image_URL` нужна для обложки в каталоге.
- После решения задачи в теории открывается разбор: доска со стрелкой хода и пояснения.
- Подробности: `КАК_УСТРОЕН_ПРОЕКТ_И_КАК_СОЗДАТЬ_УРОК.md`.

## Swagger и JWT

1. `POST /api/auth/login` с логином и паролем, скопировать `token`.
2. Кнопка Authorize, вставить токен.
3. Все методы выполняются с этим токеном.
