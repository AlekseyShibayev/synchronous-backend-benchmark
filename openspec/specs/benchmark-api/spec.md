# benchmark-api Specification

## Purpose

REST-эндпоинт `backend1` для запуска пачки синхронных сообщений в `backend2`, его JSON-контракт, валидация и использование из веб-страницы.

## Requirements

### Requirement: Запуск пачки через REST API
`backend1` SHALL предоставлять `POST /api/benchmark-runs`, принимающий JSON с полями `protocol`, `count` и `itemCount`, и возвращающий HTTP 200 с JSON, содержащим `id`, `protocol`, `requestCount`, `itemCount`, `durationMs`, `payloadBytes` и `createdAt`; результат замера сохраняется в БД `backend1`.

#### Scenario: Успешный запуск REST-пачки
- **WHEN** клиент отправляет `POST /api/benchmark-runs` с телом `{"protocol":"REST","count":5,"itemCount":100}`
- **THEN** `backend1` выполняет 5 последовательных REST-вызовов `backend2`, в каждом из которых коллекция `items` содержит 100 сгенерированных элементов, сохраняет замер в БД `backend1` и возвращает HTTP 200 с `protocol = "REST"`, `requestCount = 5`, `itemCount = 100`, положительными `durationMs` и `payloadBytes` и полем `createdAt`

#### Scenario: Успешный запуск gRPC-пачки
- **WHEN** клиент отправляет `POST /api/benchmark-runs` с телом `{"protocol":"GRPC","count":7,"itemCount":50}`
- **THEN** `backend1` выполняет 7 последовательных gRPC-вызовов `MessageService.Echo`, в каждом из которых коллекция `items` содержит 50 сгенерированных элементов, сохраняет замер и возвращает HTTP 200 с `protocol = "GRPC"`, `requestCount = 7`, `itemCount = 50`, положительными `durationMs` и `payloadBytes` и полем `createdAt`

### Requirement: Количество элементов в сообщении
Поле `itemCount` SHALL задавать количество элементов коллекции `items`, которые `backend1` генерирует для каждого отправляемого сообщения, и SHALL сохраняться вместе с замером.

#### Scenario: Количество элементов сохраняется в замере
- **WHEN** клиент отправляет `POST /api/benchmark-runs` с `itemCount = 100`
- **THEN** в БД `backend1` и в ответе API сохраняется `itemCount = 100`

### Requirement: Валидация запроса запуска
`backend1` SHALL отклонять запросы с отсутствующим или неверным `protocol`, отсутствующим `count`, `count` вне диапазона 1..10000, нечисловым `count`, отсутствующим `itemCount`, `itemCount` вне диапазона 1..1000 или нечисловым `itemCount`, возвращая HTTP 400 с JSON `{"message": "..."}` без вызова `backend2` и без сохранения замера.

#### Scenario: Количество сообщений вне диапазона
- **WHEN** клиент отправляет `count = 0` или `count = 10001`
- **THEN** `backend1` возвращает HTTP 400 с `message`, содержащим диапазон 1–10000, и не вызывает `backend2`

#### Scenario: Отсутствует количество сообщений
- **WHEN** клиент отправляет `{"protocol":"REST","itemCount":10}` без `count`
- **THEN** `backend1` возвращает HTTP 400 с сообщением о количестве и не вызывает `backend2`

#### Scenario: Количество элементов вне диапазона
- **WHEN** клиент отправляет `itemCount = 0` или `itemCount = 1001`
- **THEN** `backend1` возвращает HTTP 400 с `message`, содержащим диапазон 1–1000, и не вызывает `backend2`

#### Scenario: Отсутствует количество элементов
- **WHEN** клиент отправляет `{"protocol":"REST","count":5}` без `itemCount`
- **THEN** `backend1` возвращает HTTP 400 с сообщением о количестве элементов и не вызывает `backend2`

#### Scenario: Неизвестный протокол
- **WHEN** клиент отправляет `protocol = "SOAP"`
- **THEN** `backend1` возвращает HTTP 400 с сообщением о некорректном JSON и не вызывает `backend2`

#### Scenario: Нечисловое количество
- **WHEN** клиент отправляет `count = "abc"` или `itemCount = "abc"`
- **THEN** `backend1` возвращает HTTP 400 с сообщением о некорректном JSON и не вызывает `backend2`

### Requirement: Ошибка вызова backend2 в REST API
`backend1` SHALL возвращать HTTP 502 с JSON `{"message": "..."}` и не сохранять результат, если вызов `backend2` завершился ошибкой.

#### Scenario: backend2 недоступен
- **WHEN** `backend2` не отвечает во время выполнения пачки
- **THEN** `backend1` возвращает HTTP 502 с сообщением об ошибке вызова `backend2`, а число строк истории не увеличивается

### Requirement: Использование REST API из веб-страницы
Главная страница `backend1` SHALL запускать пачки через `POST /api/benchmark-runs`, передавая выбранные пользователем `count` и `itemCount`, и показывать пользователю сообщение `message` из ответа об ошибке, не добавляя строку в таблицу.

#### Scenario: Успешный запуск из UI
- **WHEN** пользователь нажимает кнопку «Запустить REST» или «Запустить gRPC»
- **THEN** страница отправляет JSON-запрос на `/api/benchmark-runs` с полями `protocol`, `count` и `itemCount`, а после успешного ответа обновляет таблицу истории

#### Scenario: Ошибка из UI
- **WHEN** сервер вернул 400 или 502 на запрос запуска
- **THEN** страница показывает текст `message` в блоке ошибки и оставляет таблицу истории без новой строки
