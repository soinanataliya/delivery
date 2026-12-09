PG_NAME := delivery-postgres
PG_PORT := 5433

.PHONY: up down run smoke test

up:
	@podman start $(PG_NAME) 2>/dev/null || podman run -d --name $(PG_NAME) \
		-e POSTGRES_USER=username -e POSTGRES_PASSWORD=secret -p $(PG_PORT):5432 \
		-v ./init-db:/docker-entrypoint-initdb.d:ro docker.io/library/postgres:13.3

down:
	podman rm -f $(PG_NAME)

run:
	DB_PORT=$(PG_PORT) GEO_SERVICE_GRPC_HOST=localhost GEO_SERVICE_GRPC_PORT=5005 \
	APP_GRPC_GEO_SERVICE_EMBEDDED=true mvn spring-boot:run -Dformatter.skip=true

smoke:
	curl -s -X POST http://localhost:8082/api/v1/couriers -H "Content-Type: application/json" -d '{"name":"Вася"}'; echo
	curl -s -X POST http://localhost:8082/api/v1/orders -H "Content-Type: application/json" -d '{"id":"c2a4d1e6-0000-4000-8000-000000000001","address":{"country":"Россия","city":"Москва","street":"Тверская","house":"1","apartment":""},"volume":5}'; echo
	sleep 2
	curl -s http://localhost:8082/api/v1/orders/active; echo

test:
	mvn test -Dformatter.skip=true
