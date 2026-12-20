# Synchronous Backend Benchmark

Небольшое приложение для сравнения **REST** и **gRPC**. Оно отправляет сообщения из одного сервиса в другой и показывает время выполнения и размер переданных данных.

![Результаты замеров REST и gRPC](docs/benchmark-results-table.png)

Схема взаимодействия backend1 и backend2:

![Схема взаимодействия backend1 и backend2](docs/backend-interaction-scheme.png)

## Запуск

Нужны Docker и Docker Compose v2.

```bash
docker compose up --build -d
```

Откройте страницу: <http://localhost:8080/>

## Как пользоваться

1. Укажите количество сообщений для REST и для gRPC.
2. Нажмите «Запустить REST» или «Запустить gRPC».
3. Посмотрите результат в таблице внизу страницы.

На странице также можно посмотреть схему приложения и пример сообщения в форматах REST и gRPC.

## Остановка

```bash
docker compose down
```

Удалить контейнеры и данные баз:

```bash
docker compose down -v
```

## Лицензия

MIT — см. [LICENSE](LICENSE).
