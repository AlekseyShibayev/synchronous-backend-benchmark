# message-processing Specification

## Purpose

Приём и обработка синхронных сообщений в `backend2` по REST и gRPC с echo-ответом и сохранением каждого сообщения в БД `backend2`.

## Requirements

### Requirement: Модель сообщения с коллекцией элементов
Передаваемое от `backend1` к `backend2` сообщение SHALL содержать `externalId`, `text` и коллекцию `items`, каждый элемент которой содержит поля `key` и `value`. Количество элементов коллекции SHALL задаваться параметром `itemCount` запроса запуска замера, а сами элементы SHALL генерироваться на стороне `backend1` перед отправкой.

#### Scenario: Генерация коллекции на backend1
- **WHEN** `backend1` запускает замер с `itemCount = 3`
- **THEN** каждое отправляемое сообщение содержит ровно 3 элемента `items` с непустыми уникальными в пределах сообщения `key` и `value`

### Requirement: Обработка сообщения по REST
`backend2` SHALL принимать `POST /api/messages` с JSON-телом, содержащим `externalId`, `text` и коллекцию `items`, сохранять сообщение вместе с элементами коллекции в БД `backend2` и возвращать echo-ответ с тем же идентификатором и текстом.

#### Scenario: Успешный REST-вызов
- **WHEN** `backend1` отправляет `POST /api/messages` с телом `{"externalId": "...", "text": "...", "items": [{"key": "...", "value": "..."}]}`
- **THEN** `backend2` сохраняет запись в БД `backend2` и отвечает HTTP 200 с JSON, содержащим `externalId`, `text` и время обработки

#### Scenario: Некорректное тело запроса
- **WHEN** в `POST /api/messages` передано пустое или отсутствующее поле `text`
- **THEN** `backend2` отвечает HTTP 500 и не сохраняет сообщение

#### Scenario: Некорректная коллекция
- **WHEN** в `POST /api/messages` передана отсутствующая, пустая или содержащая пустые `key`/`value` коллекция `items`
- **THEN** `backend2` отвечает HTTP 500 и не сохраняет сообщение

### Requirement: Обработка сообщения по gRPC
`backend2` SHALL обслуживать унарный gRPC-метод `MessageService.Echo`, принимающий `EchoRequest` с `external_id`, `text` и repeated-коллекцией `items` (элементы `MessageItem` с полями `key` и `value`), сохранять сообщение вместе с элементами коллекции в БД `backend2` и возвращать echo-ответ с тем же идентификатором и текстом.

#### Scenario: Успешный gRPC-вызов
- **WHEN** `backend1` вызывает `MessageService.Echo` с `externalId`, `text` и коллекцией `items`
- **THEN** `backend2` сохраняет запись в БД `backend2` и возвращает ответ с теми же `externalId` и `text`

#### Scenario: Некорректная коллекция в gRPC
- **WHEN** `backend1` вызывает `MessageService.Echo` без элементов `items` или с пустыми `key`/`value`
- **THEN** `backend2` возвращает ошибку `INVALID_ARGUMENT` и не сохраняет сообщение

### Requirement: Одинаковый результат для обоих протоколов
`backend2` SHALL обрабатывать сообщения по REST и gRPC одинаково: сохранять каждое входящее сообщение вместе с коллекцией элементов и возвращать его текст без изменений.

#### Scenario: Сравнение ответов
- **WHEN** в `backend2` отправлено сообщение с одинаковым текстом и одинаковой коллекцией `items` по REST и по gRPC
- **THEN** в БД `backend2` появляются две записи с этим текстом и коллекцией, а оба ответа содержат исходный текст
