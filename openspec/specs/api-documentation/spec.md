# api-documentation Specification

## Purpose

Документация REST API обоих бекендов в формате OpenAPI и просмотр её через Swagger UI.

## Requirements

### Requirement: OpenAPI-документация backend1
`backend1` SHALL отдавать OpenAPI-документ по `GET /v3/api-docs` с описанием эндпоинта `/api/benchmark-runs` и SHALL отдавать Swagger UI по `GET /swagger-ui/index.html`.

#### Scenario: Документ backend1 доступен
- **WHEN** пользователь запрашивает `http://localhost:8080/v3/api-docs`
- **THEN** `backend1` возвращает HTTP 200 с JSON OpenAPI, содержащим путь `/api/benchmark-runs` и схемы запроса/ответа

#### Scenario: Swagger UI backend1 открывается
- **WHEN** пользователь открывает `http://localhost:8080/swagger-ui/index.html`
- **THEN** `backend1` возвращает HTTP 200 со страницей Swagger UI

### Requirement: OpenAPI-документация backend2
`backend2` SHALL отдавать OpenAPI-документ по `GET /v3/api-docs` с описанием эндпоинта `/api/messages` и SHALL отдавать Swagger UI по `GET /swagger-ui/index.html`.

#### Scenario: Документ backend2 доступен
- **WHEN** пользователь запрашивает `http://localhost:8081/v3/api-docs`
- **THEN** `backend2` возвращает HTTP 200 с JSON OpenAPI, содержащим путь `/api/messages` и схемы запроса/ответа

#### Scenario: Swagger UI backend2 открывается
- **WHEN** пользователь открывает `http://localhost:8081/swagger-ui/index.html`
- **THEN** `backend2` возвращает HTTP 200 со страницей Swagger UI

### Requirement: Контроллеры на основе OpenAPI
REST-контроллеры `backend1` и `backend2` SHALL реализовывать интерфейсы, сгенерированные из OpenAPI-спецификаций проектов, чтобы контракт эндпоинтов задавался спецификацией, а не ручным описанием маппингов.

#### Scenario: Изменение спецификации меняет контракт
- **WHEN** в OpenAPI-спецификации проекта изменяется путь или схема запроса
- **THEN** при сборке обновляется сгенерированный интерфейс контроллера, и реализация обязана соответствовать новому контракту
