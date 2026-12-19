# message-processing Specification

## Purpose

Приём и обработка синхронных сообщений в `backend2` по REST и gRPC с echo-ответом и сохранением каждого сообщения в БД `backend2`.

## Requirements

### Requirement: Обработка сообщения по REST
`backend2` SHALL принимать `POST /api/messages` с JSON-телом, содержащим идентификатор и текст сообщения, сохранять сообщение в БД `backend2` и возвращать echo-ответ с тем же идентификатором и текстом.

#### Scenario: Успешный REST-вызов
- **WHEN** `backend1` отправляет `POST /api/messages` с телом `{"externalId": "...", "text": "..."}`
- **THEN** `backend2` сохраняет запись в БД `backend2` и отвечает HTTP 200 с JSON, содержащим `externalId`, `text` и время обработки

#### Scenario: Некорректное тело запроса
- **WHEN** в `POST /api/messages` передано пустое или отсутствующее поле `text`
- **THEN** `backend2` отвечает HTTP 400 и не сохраняет сообщение

### Requirement: Обработка сообщения по gRPC
`backend2` SHALL обслуживать унарный gRPC-метод `MessageService.Echo`, сохранять сообщение в БД `backend2` и возвращать echo-ответ с тем же идентификатором и текстом.

#### Scenario: Успешный gRPC-вызов
- **WHEN** `backend1` вызывает `MessageService.Echo` с `externalId` и `text`
- **THEN** `backend2` сохраняет запись в БД `backend2` и возвращает ответ с теми же `externalId` и `text`

### Requirement: Одинаковый результат для обоих протоколов
`backend2` SHALL обрабатывать сообщения по REST и gRPC одинаково: сохранять каждое входящее сообщение и возвращать его текст без изменений.

#### Scenario: Сравнение ответов
- **WHEN** в `backend2` отправлено сообщение с одинаковым текстом по REST и по gRPC
- **THEN** в БД `backend2` появляются две записи с этим текстом, а оба ответа содержат исходный текст
