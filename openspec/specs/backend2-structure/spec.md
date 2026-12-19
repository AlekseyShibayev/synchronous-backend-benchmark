# backend2-structure Specification

## Purpose

Организация исходного кода `backend2` по слоям `controller`, `service`, `model`, `repository` и служебному пакету `temp` с минимальным объёмом кода.

## Requirements

### Requirement: Слоистая структура пакетов backend2
Исходный код `backend2` SHALL размещаться в пакетах `controller`, `service`, `model`, `repository` и `temp`: REST- и gRPC-контроллеры и обработчик ошибок — в `controller`, бизнес-логика — в `service`, сущность и модели — в `model`, доступ к БД — в `repository`, конфигурация и вспомогательные классы — в `temp`. В корневом пакете `backend2` SHALL оставаться только класс `Backend2Application`.

#### Scenario: Расположение классов backend2
- **WHEN** выполняется сборка `backend2`
- **THEN** все классы `backend2`, кроме `Backend2Application`, находятся в пакетах `controller`, `service`, `model`, `repository` или `temp`, а пакетов `grpc`, `message` и `web` нет

#### Scenario: Генерация моделей и контроллеров из OpenAPI
- **WHEN** выполняется задача `openApiGenerate` для `backend2`
- **THEN** сгенерированный интерфейс контроллера размещается в пакете `controller`, а сгенерированные модели — в пакете `model`

### Requirement: Минимальный объём кода backend2
`backend2` SHALL содержать только необходимые классы для приёма сообщений, их сохранения и echo-ответа: без дублирующих сервисов, лишних классов-обёрток и ручного boilerplate там, где достаточно Lombok и генерации из OpenAPI.

#### Scenario: Обработка сообщения без лишних слоёв
- **WHEN** `backend2` принимает сообщение по REST или gRPC
- **THEN** контроллер валидирует запрос, преобразует его в общие элементы `MessageItem` и передаёт в `MessageService`, который сохраняет сообщение через `MessageRepository`

#### Scenario: Вспомогательная конфигурация в temp
- **WHEN** в `backend2` есть класс конфигурации gRPC-сервера
- **THEN** он находится в пакете `temp`, а не в `controller`, `service`, `model` или `repository`
