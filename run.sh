#!/usr/bin/env bash
set -euo pipefail

cd "$(dirname "$0")"

COMPOSE_FILES=(
	-f deployments/docker-compose.external.yml
	-f deployments/docker-compose.services.yml
)

REBUILD=false
for arg in "$@"; do
	case "$arg" in
		-w) REBUILD=true ;;
		*) echo "Unknown option: $arg" >&2; exit 1 ;;
	esac
done

if [[ "$REBUILD" == true ]]; then
	echo "==> Tearing down existing containers"
	docker compose "${COMPOSE_FILES[@]}" down
fi

echo "==> Building jars with Gradle"
./gradlew bootJar :tools:migrations:classes

echo "==> Starting postgres"
docker compose "${COMPOSE_FILES[@]}" up -d --wait postgres

echo "==> Running database migrations (Flyway)"
./gradlew :tools:migrations:migrate

echo "==> Starting application services"
docker compose "${COMPOSE_FILES[@]}" up -d --build --wait

echo "==> Application is up:"
echo "    App (Angular via BFF):   http://localhost:8080"
echo "    Swagger UI:              http://localhost:8080/swagger-ui/index.html"
echo "    asset-admin:             http://localhost:8081"
echo "    transaction-admin:       http://localhost:8082"
echo "    holding-admin:           http://localhost:8083"
echo "    price-admin:             http://localhost:8084"
echo "    portfolio-admin:         http://localhost:8085"
echo "    ca-admin:                http://localhost:8086"
echo "    Postgres:                localhost:5432 (db=portfolio, user=postgres)"
echo "    pgAdmin:                 http://localhost:5050 (admin@portfolio.com / admin)"
