# M-54 — Portfolio Manager

Multi-module Gradle project. Kotlin + Spring Boot 4 microservices, JPA, PostgreSQL, Angular 22 client.

## Modules

- `system/asset-admin` — CRUD de assets. Porta 8081. `/api/assets`
- `system/transaction-admin` — operações de compra/venda. Porta 8082. `/api/transactions`
- `system/web-server` — BFF Kotlin que agrega os dois serviços. Porta 8080. `/api/**`, serve o client Angular estático (SPA fallback para `index.html`) e Swagger UI em `/swagger-ui/index.html` (springdoc-openapi).
- `system/holding-admin` — calcula e armazena posições por ativo (quantidade, preço médio ponderado, custo total). Porta 8083. `GET /api/holdings`, `GET /api/holdings/{assetId}`, `POST /api/holdings/recalculate`. Tabela `holdings` (migration V3). O recálculo é disparado automaticamente pelo `transaction-admin` (`HoldingAdminNotifier` → POST `/api/holdings/recalculate`) após create/update/delete de transação — falhas na notificação são logadas e não afetam a operação.
- `tools/migrations` — projeto Gradle `:tools:migrations` (Java + Flyway), membro do grupo `tools` assim como `system/*`. Task `./gradlew :tools:migrations:migrate` aplica as migrations de `tools/migrations/src/main/resources/db/migration` e encerra. Conexão via env `DATABASE_URL`/`DATABASE_USER`/`DATABASE_PASSWORD` (default localhost:5432/portfolio). `baselineOnMigrate` habilitado para adoção em bancos existentes.
- `system/web-server/client` — Angular 22 (standalone, signals). Build via `npm run build`; o Gradle (`buildWebClient`/`copyWebClient` em `web-server/build.gradle`) roda o build e copia `client/dist/client/browser` para `static/` dentro do jar.

## Build & run

- Backend: `./gradlew bootJar` (gera `*/build/libs/*.jar`) ou `./gradlew :system:asset-admin:bootRun` etc.
- Imagens Docker: `build-images.sh` (na raiz) — compila os jars, roda `./gradlew :tools:migrations:migrate` (Flyway) e depois `docker build` em cada módulo (`system/*/Dockerfile`, base `eclipse-temurin:25-jre`).
- Deploy completo: `./run.sh` (raiz) — builda os jars, sobe o Postgres, espera o healthcheck, roda `./gradlew :tools:migrations:migrate` (Flyway) e só então sobe os serviços de negócio (`up -d --build --wait`). `-w` derruba tudo antes (`compose down`).
- Schema do banco é gerenciado pelo Flyway (migrations em `tools/`); os serviços usam `ddl-auto: validate`.
- Acesso ao banco: Postgres em `localhost:5432` (db `portfolio`, user/pass `postgres`) e pgAdmin em http://localhost:5050 (admin@portfolio.com / admin) — serviço `pgadmin` em `deployments/docker-compose.external.yml`, sobe junto com o `run.sh`; conexão `portfolio` pré-configurada via `deployments/pgadmin/servers.json` (pedirá a senha `postgres` no primeiro uso).
- Frontend: não precisa rodar separado — o build do `web-server` já embute o Angular. Para dev com hot-reload: `cd system/web-server/client && npm start` (porta 4200, chama o BFF em 8080).

## Convenções

- Kotlin 2.4.21, JVM target 24 (alinhado com `options.release = 24` do JavaCompile).
- Credenciais do datasource estão em `application.yml` de cada módulo — mover para variáveis de ambiente antes de produção.
