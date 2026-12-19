# payload-preview Specification

## Purpose

Предпросмотр отправляемого сообщения: JSON-запрос для REST и его аналог в виде protobuf-сообщения для gRPC с размерами в байтах.

## Requirements

### Requirement: REST-эндпоинт предпросмотра сообщения
`backend1` SHALL предоставлять `GET /api/payload-preview` с необязательным query-параметром `itemCount` (целое 1..1000, по умолчанию 100), возвращающий HTTP 200 с JSON, содержащим `externalId`, `text`, `itemCount`, `restJson`, `restBytes`, `grpcText`, `grpcBytes` и `grpcMethod` для примера первого сообщения новой пачки, одинакового для REST и gRPC.

#### Scenario: Пример содержит одинаковые поля для обоих протоколов
- **WHEN** клиент запрашивает `GET /api/payload-preview`
- **THEN** `externalId` оканчивается на `-1`, `text` равен `message-<externalId>`, `itemCount` равен 100, а `restJson` и `grpcText` содержат эти же значения

#### Scenario: Размеры соответствуют реальным полезным нагрузкам
- **WHEN** получен ответ `/api/payload-preview`
- **THEN** `restBytes` равен размеру компактного UTF-8 JSON-тела запроса, `grpcBytes` равен размеру сериализованного protobuf-сообщения `EchoRequest`, оба значения положительны, а `grpcMethod` содержит полное имя `MessageService/Echo`

### Requirement: Коллекция items в примере сообщения
`backend1` SHALL включать в пример сообщения коллекцию `items` из `itemCount` сгенерированных элементов с полями `key` и `value` и SHALL возвращать HTTP 400 с JSON `{"message": "..."}` при `itemCount` вне диапазона 1..1000.

#### Scenario: Пример с заданным количеством элементов
- **WHEN** клиент запрашивает `GET /api/payload-preview?itemCount=5`
- **THEN** `itemCount` равен 5, а `restJson` и `grpcText` содержат 5 элементов коллекции `items` с непустыми `key` и `value`

#### Scenario: Некорректное количество элементов
- **WHEN** клиент запрашивает `GET /api/payload-preview?itemCount=0` или `itemCount=1001`
- **THEN** `backend1` возвращает HTTP 400 с JSON `{"message": "..."}`

### Requirement: Отображение примера сообщения на странице
Главная страница `backend1` SHALL размещать блок «Как работает приложение» после блоков «Параметры запуска» и «Результаты замеров»; внутри него SHALL быть вложенный блок «Как выглядят отправляемые сообщения», скрытый по умолчанию общей кнопкой «Развернуть»/«Скрыть»; внутри блока SHALL быть карточка REST с JSON-телом запроса и размером в байтах, расположенная над карточкой gRPC с текстовым представлением protobuf `EchoRequest`, именем метода и размером в байтах, а также кнопка «Обновить пример».

#### Scenario: Загрузка страницы
- **WHEN** пользователь открывает `/` в браузере
- **THEN** содержимое блока примеров скрыто, общая кнопка переключателя подписана «Развернуть», при этом страница запрашивает `/api/payload-preview` и заполняет карточки REST и gRPC

#### Scenario: Обновление примера
- **WHEN** пользователь нажимает «Обновить пример»
- **THEN** страница запрашивает новый пример с новым `externalId` и текущим `itemCount` и обновляет обе карточки
