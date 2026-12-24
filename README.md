# Media Portal

REST API для управления статьями, видео, подкастами и эпизодами.

## Запуск

Понадобится Docker с Docker Compose v2. Java, Gradle и PostgreSQL устанавливать отдельно не нужно.
Выполняйте команды из корня проекта.

1. Если файла `.env` ещё нет, создайте его из шаблона.

   ```sh
   cp .env.example .env
   ```

2. Укажите в `.env` имя пользователя PostgreSQL (`DB_USER`) и пароль (`DB_PASSWORD`).
   Если порт `8080` занят, задайте другой, например `APP_PORT=8081`.

3. Запустите приложение и PostgreSQL.

   ```sh
   docker compose up --build -d
   ```

   Flyway применит миграции автоматически. В выводе `docker compose logs -f app` дождитесь
   `Started MediaPortalApplication`. Нажмите `Ctrl+C`, чтобы закрыть логи.

## Адреса

Если меняли `APP_PORT`, замените `8080` в адресах.

- Приложение — http://127.0.0.1:8080
- [Swagger UI](http://127.0.0.1:8080/swagger-ui/index.html)
- [Список статей](http://127.0.0.1:8080/api/v1/content/articles) — на пустой базе вернёт `[]`.

## Демонстрационный сценарий

В Swagger UI откройте нужную операцию, нажмите **Try it out**, заполните параметры и нажмите **Execute**.
Все пути ниже указаны относительно `/api/v1/content`.

1. Создайте статью через `POST /articles`. В ответе `201 Created` скопируйте `id` для следующих шагов.

   ```json
   {
     "title": "Как работает JVM",
     "author": "Анна",
     "text": "Виртуальная машина Java исполняет байткод."
   }
   ```

2. Измените текст через `PATCH /articles/{id}` с телом `{"text":"Новая редакция"}`. Заголовок и автор сохранятся.
3. Опубликуйте статью через `PATCH /articles/{id}/publish`. В ответе появится дата публикации `publishedAt`.
4. Выполните `GET /articles` с параметром `published=true`. Убедитесь, что статья есть в списке.
5. Удалите статью через `DELETE /articles/{id}`. Ожидается `204 No Content`.
6. Запросите удалённую статью через `GET /articles/{id}`. Ожидается `404 Not Found`.

Для проверки всех эндпоинтов импортируйте в Postman [коллекцию Media Portal](postman/media-portal.postman_collection.json).
Если меняли порт, обновите `baseUrl` в переменных коллекции. Запустите коллекцию через **Collection Runner**.
Коллекция подставляет ID автоматически и удаляет созданные записи в конце каждого сценария.

## Остановка

```sh
docker compose down
```

Данные PostgreSQL сохраняются в томе `postgres_data`.
