# Synchronous Backend Benchmark — заметки для агентов

## Проект

Демо-стенд сравнения синхронного REST и gRPC между двумя Spring Boot 4 бекендами: время выполнения и объём отправленных данных.

- `settings.gradle`, `build.gradle`, `gradle/`, `gradlew` — Gradle 9.9.1 multi-module сборка (Spring Boot 4.2.1, Lombok 1.18.48, protobuf plugin 0.10.1, openapi generator 7.28.0); модули `common`, `backend1`, `backend2`.
- Корень Java-пакетов — `io.github.alekseyshibayev.synchronousbackendbenchmark` (`io/github/alekseyshibayev/synchronousbackendbenchmark/...`), `groupId` — `io.github.alekseyshibayev`.
- `common/` — общая библиотека: `echo.proto` (proto-пакет `io.github.alekseyshibayev.synchronousbackendbenchmark.echo.v1`, `java_package=...common.grpc`) и сгенерированные gRPC-классы, `MessagePayload`, `MessageContract`.
- `backend1/` — Java 21, Spring Boot 4, Thymeleaf + `fetch`, Spring Data JPA; REST API из `src/main/resources/openapi/backend1-api.yaml` (`/api/benchmark-runs`, `/api/payload-preview`); UI на `/`: схема работы приложений, предпросмотр REST JSON и gRPC protobuf, замер пачек (время и `payloadBytes`), БД `db1`.
- `backend2/` — Java 21, Spring Boot 4, Spring Data JPA, gRPC-сервер; REST API из `src/main/resources/openapi/backend2-api.yaml` (`/api/messages`); приём REST и gRPC, echo, БД `db2`.
- `docker-compose.yml` — `db1`, `db2`, `backend1` (8080), `backend2` (8081 REST и 9090 gRPC).
- `openspec/` — спецификации проекта.

## Команды

```bash
./gradlew test                           # все модули из корня
./gradlew :backend1:test
./gradlew :backend2:test
./gradlew :backend1:bootJar :backend2:bootJar
docker compose up --build -d --wait
openspec validate --strict --all
```

Gradle локально не установлен — используйте `./gradlew` из корня проекта.

## Правила

- Агенту запрещено редактировать `README.md` без явного согласия человека.
- `README.md` написан для человека: держи его максимально простым и понятным.
- REST-контроллеры не пишутся с нуля: сначала меняется OpenAPI-спека в `src/main/resources/openapi/`, затем контроллер реализует сгенерированный интерфейс.
- Общие для бекендов вещи (gRPC-контракт, модель сообщения, лимиты) хранятся в `common/`, не дублируются.
- Boilerplate скрывается Lombok (`@Getter`, `@RequiredArgsConstructor`, `@NoArgsConstructor`, `@StandardException`, `@UtilityClass`).
- Версии gRPC/protobuf (`1.84.1`/`4.36.2`) согласованы с BOM Spring Boot 4.2.1; не меняйте одну без другой.
- `payloadBytes` — сумма размеров полезной нагрузки отправленных запросов: UTF-8 JSON-тело для REST, `EchoRequest.getSerializedSize()` для gRPC (без заголовков и ответов).
- В OpenAPI-задачах Gradle обязательны `globalProperties = [apis: '', models: '', supportingFiles: 'false']` — иначе генератор создаёт служебный `pom.xml`; Maven в проекте не используется.
- Новые REST-эндпоинты добавляются в OpenAPI-спеку, затем реализуются через сгенерированный интерфейс; новые блоки UI — в `templates/index.html`, `static/js/app.js` и `static/css/app.css`.
- Артефакты OpenSpec пишутся на русском; заголовки структуры и ключевые слова SHALL/MUST — на английском.
- Пароль БД по умолчанию `benchmark` предназначен только для локального Docker Compose.
