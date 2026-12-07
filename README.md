# Демо проект к курсу "Domain Driven Design и Clean Architecture на языке Java"
📚 Подробнее о курсе: [microarch.ru/courses/ddd/languages/java](https://microarch.ru/courses/ddd/languages/java?utm_source=gitlab&utm_medium=repository)

---

## Условия использования

Вы можете использовать и модифицировать данный код **в образовательных целях**, при условии сохранения ссылки на курс и оригинального источника.

---

## Как запустить

```bash
make up      # postgres (podman, порт 5433)
make run     # приложение → API на :8082
make smoke   # курьер + заказ + назначение Job-ой
make down    # удалить postgres
```

См. `Makefile`. Без него: поднять PostgreSQL (5433) и запустить `mvn spring-boot:run` с `DB_PORT=5433`, `GEO_SERVICE_GRPC_HOST=localhost`, `APP_GRPC_GEO_SERVICE_EMBEDDED=true` (локальная заглушка Geo; без неё нужен реальный gRPC-сервис Geo на `:5004`).

Контракт API: `config/contracts/openapi.yml`.

---

# Запросы к БД
```
SELECT * public.assignments;
SELECT * FROM public.couriers;
SELECT * FROM public.orders;
SELECT * public.outbox;
```

# Очистка БД (все кроме справочников)
```
DELETE FROM public.assignments;
DELETE FROM public.couriers;
DELETE FROM public.orders;

DELETE FROM public.outbox;
```

# Генерация HTTP сервера
```
mvn clean compile
```

# Генерация gRPC клиента из Protobuf
```
mvn clean compile
```
# Генерация интеграционных событий Kafka из Protobuf
```
mvn clean compile
```

## Лицензия

Код распространяется под лицензией [MIT](./LICENSE).  
© 2025 microarch.ru