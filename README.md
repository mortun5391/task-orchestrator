# Task Orchestrator

Task Orchestrator — микросервис для приёма и асинхронного выполнения задач с приоритизацией. Сервис принимает задачи от внешних систем, сохраняет их в PostgreSQL, обрабатывает параллельно, учитывает приоритет, хранит результаты и отдаёт статус через REST API.

## Ключевая идея

Задачи — это записи в БД. Отдельный диспетчер периодически «захватывает» задачи в порядке приоритета (HIGH → MEDIUM → LOW) через механизм `FOR UPDATE SKIP LOCKED`, помечает их как `PROCESSING`, затем передаёт на обработку соответствующему `TaskHandler` в пул потоков. Результат и статус сохраняются обратно в БД.

## Архитектура и компоненты

- **TaskEntity** — сущность задачи в БД (статусы, приоритет, payload/result, тайминги, ретраи).
- **TaskRepository** — доступ к БД, включает SQL‑захват задач по приоритету.
- **TaskHandler** — интерфейс обработки задачи (паттерн «Стратегия»). Реализации выбираются по `type`.
- **TaskDispatcherService** — периодически забирает задачи пачкой и запускает их выполнение.
- **TaskExecutionService** — выполняет задачу, обрабатывает успех/ошибки/ретраи.
- **TaskService** — создание задач и чтение/фильтрация.
- **API** — создание задачи, чтение статуса, список с фильтрацией.

## Модель данных

Таблица `tasks` (Liquibase):

- `id` (UUID)
- `type` (тип задачи)
- `priority` (HIGH/MEDIUM/LOW)
- `status` (PENDING/PROCESSING/SUCCESS/FAILED)
- `payload_json` (JSONB)
- `result_json` (JSONB)
- `error_message` (TEXT)
- `retry_count`, `max_retries`, `next_run_at`
- `created_at`, `updated_at`, `started_at`, `finished_at`
- `worker_id`

Индексы на `status`, `priority`, `created_at`, `next_run_at`, `worker_id`.

## Алгоритм захвата задач (priority queue на SQL)

Раз в `dispatcher.interval-ms` выполняется SQL‑захват:

```
UPDATE tasks
SET status = 'PROCESSING', started_at = NOW(), worker_id = :workerId, updated_at = NOW()
WHERE id IN (
  SELECT id
  FROM tasks
  WHERE status = 'PENDING'
    AND (next_run_at IS NULL OR next_run_at <= NOW())
  ORDER BY CASE priority
    WHEN 'HIGH' THEN 3
    WHEN 'MEDIUM' THEN 2
    WHEN 'LOW' THEN 1
    ELSE 0
  END DESC, created_at
  LIMIT :limit
  FOR UPDATE SKIP LOCKED
)
```

`SKIP LOCKED` позволяет нескольким инстансам сервиса безопасно конкурировать за задачи без блокировок и без double‑processing.

## Асинхронность и потоки

Обработка задач запускается через `ExecutorService` на виртуальных потоках Java 21 (`Executors.newVirtualThreadPerTaskExecutor()`). Это позволяет масштабировать конкурентную обработку без большого количества «тяжёлых» потоков.

## Retry‑механизм

Если обработчик возвращает `RetryableFailure`, задача переводится обратно в `PENDING`, увеличивается `retry_count`, задаётся `next_run_at` с бэкофом `retry.backoff-ms`. Если `retry_count` превышает `max_retries`, задача становится `FAILED`.

## Типы задач

В проекте есть примеры:

- `IMAGE_RESIZE` — имитация ресайза изображения
- `REPORT_GENERATION` — имитация генерации отчёта

Добавление нового типа = новая реализация `TaskHandler` и регистрация как Spring‑компонента.

## REST API

### Создать задачу

`POST /api/v1/tasks`

```json
{
  "type": "IMAGE_RESIZE",
  "priority": "HIGH",
  "payload": {
    "source": "s3://bucket/image.png",
    "width": 1280,
    "height": 720
  },
  "maxRetries": 3
}
```

Ответ:

```json
{
  "id": "2b3c16c3-3580-4a69-8e1b-4a4cbb33f0c4",
  "status": "PENDING",
  "createdAt": "2024-01-20T12:00:00Z"
}
```

### Получить статус и результат

`GET /api/v1/tasks/{id}`

Ответ зависит от статуса:

- `PENDING` — `nextRunAt`
- `PROCESSING` — `startedAt`
- `SUCCESS` — `result`
- `FAILED` — `errorMessage`

### Список задач

`GET /api/v1/tasks?status=PENDING&type=IMAGE_RESIZE&priority=HIGH&page=0&size=20`

## Документация API

OpenAPI доступен по адресу:
- Swagger UI: `http://localhost:8080/swagger-ui`

## Конфигурация

`application.yml`:

- `taskorchestrator.dispatcher.batch-size`
- `taskorchestrator.dispatcher.interval-ms`
- `taskorchestrator.retry.max-retries`
- `taskorchestrator.retry.backoff-ms`
- `SPRING_DOCKER_COMPOSE_ENABLED` (авто‑compose по умолчанию выключен)

## Запуск

### Вариант 1 — Docker Compose (полный стек)

```bash
sudo docker compose up --build
```

### Вариант 2 — локально + Docker‑БД

```bash
sudo docker compose up -d db
export DB_URL=jdbc:postgresql://localhost:5433/taskdb
export DB_USER=taskuser
export DB_PASSWORD=taskpass
mvn spring-boot:run
```

### Вариант 3 — локально с собственной PostgreSQL

```bash
export DB_URL=jdbc:postgresql://localhost:5432/taskdb
export DB_USER=ваш_пользователь
export DB_PASSWORD=ваш_пароль
mvn spring-boot:run
```

## Автопроверка

```bash
./scripts/verify.sh
```

Скрипт собирает проект, запускает сервис на временном порту и проверяет `/actuator/health`. Перед запуском убедитесь, что PostgreSQL доступна.

## Технологии

- Java 21 (virtual threads, records, sealed)
- Spring Boot 3 (Web, Data JPA, Validation)
- PostgreSQL
- Liquibase
- Docker / Docker Compose
- OpenAPI (springdoc)
