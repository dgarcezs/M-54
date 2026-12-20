# M-54 — Portfolio Manager

Multi-module Gradle project. Kotlin + Spring Boot 4 microservices, JPA, PostgreSQL, Angular 22 client.

## Modules

- `system/asset-admin` — CRUD de assets. Porta 8081. `/api/assets` (campo `type` é o `code` de um cadastro auxiliar). Também mantém o catálogo de tipos de asset: `/api/asset-types` (tabela `asset_types`, migration V8).
- `system/transaction-admin` — operações de compra/venda. Porta 8082. `/api/transactions`
- `system/web-server` — BFF Kotlin que agrega os dois serviços. Porta 8080. `/api/**`, serve o client Angular estático (SPA fallback para `index.html`) e Swagger UI em `/swagger-ui/index.html` (springdoc-openapi).
- `system/holding-admin` — calcula e armazena posições **por portfolio, por data** (saldo diário por ativo: quantidade, preço médio ponderado, PU do dia, valor de mercado, custo). Porta 8083. `GET /api/holdings` (filtros `?portfolioId=`, `?assetId=`), `GET /api/holdings/latest`, `GET /api/holdings/{portfolioId}/{assetId}`, `POST /api/holdings/recalculate`. Tabela `holdings` com unique `(portfolio_id, asset_id, holding_date)` (migrations V5+V6). O recálculo é disparado automaticamente pelo `transaction-admin` (`HoldingAdminNotifier` → POST `/api/holdings/recalculate`) após create/update/delete de transação — falhas na notificação são logadas e não afetam a operação. Busca transações do `transaction-admin`, PUs do `price-admin` e portfólios do `portfolio-admin` via REST. Transações entram no cálculo quando `portfolioId` bate e `tradeDate` está em `[startDate, as_of_date]` (`as_of_date` nulo = sem limite). Tipos de operação: `BUY`, `SELL`, `CARREGAMENTO` (define quantidade e preço médio absolutos — para carregar saldos iniciais).
- `system/price-admin` — CRUD de preços diários (PU) por asset e data. Porta 8084. `/api/prices` com filtros `?assetId=`, `?from=`, `?to=`. Tabela `asset_prices` com unique `(asset_id, price_date)` (migration V4). Também importa cotações: `POST /api/prices/import?date=YYYY-MM-DD` (data opcional — sem ela usa a última cotação; com ela busca o fechamento histórico via `period1`/`period2` + `indicators.quote[].close`) busca assets `type=STOCK` no asset-admin e consulta o Yahoo Finance (`/v8/finance/chart/{TICKER}.SA` — sufixo `.SA` assumido para B3), fazendo upsert em `asset_prices` pela data da cotação (`regularMarketTime`/timestamps → fuso America/Sao_Paulo). Roda também via `@Scheduled` diário (`price.import.cron`, default 21:30 America/Sao_Paulo). Google Finance foi descartado: sem API pública e scraping bloqueado por redirect de consentimento.
- `system/portfolio-admin` — CRUD de portfólios (descrição, `startDate`, `currentDate` — mapeado para a coluna `as_of_date`, pois `current_date` é palavra reservada do Postgres; data limite para o cálculo de saldos, nulo = sem limite). Porta 8085. `/api/portfolios`. Tabela `portfolios` (migration V6).
- `system/ca-admin` — CRUD de proventos em dinheiro (dividendos, JCP, etc.) por portfolio+asset. Porta 8086. `/api/provents` com filtros `?portfolioId=`, `?assetId=`, `?type=`, `?from=`, `?to=`. Campos: data de pagamento, tipo (DIVIDEND/JCP/RENT/AMORTIZATION/OTHER), quantidade base, valor bruto, impostos, taxa de imposto; `netValue` é calculado no servidor como `grossValue − taxAmount` (migration V7, tabela `cash_provents`). O campo `type` referencia o catálogo `/api/provent-types` (tabela `provent_types`, migration V8).
- `tools/migrations` — projeto Gradle `:tools:migrations` (Java + Flyway), membro do grupo `tools` assim como `system/*`. Task `./gradlew :tools:migrations:migrate` aplica as migrations de `tools/migrations/src/main/resources/db/migration` (V1–V8) e encerra. Conexão via env `DATABASE_URL`/`DATABASE_USER`/`DATABASE_PASSWORD` (default localhost:5432/portfolio). `baselineOnMigrate` habilitado para adoção em bancos existentes.
- `system/web-server/client` — Angular 22 (standalone, signals). Build via `npm run build`; o Gradle (`buildWebClient`/`copyWebClient` em `web-server/build.gradle`) roda o build e copia `client/dist/client/browser` para `static/` dentro do jar.

## Build & run

- Backend: `./gradlew bootJar` (gera `*/build/libs/*.jar`) ou `./gradlew :system:asset-admin:bootRun` etc.
- Imagens Docker: `build-images.sh` (na raiz) — compila os jars e roda `docker build` em cada módulo (`system/*/Dockerfile`, base `eclipse-temurin:25-jre`). Não depende de infraestrutura (sem migrations/banco).
- Deploy completo: `./run.sh` (raiz) — builda os jars, sobe o Postgres, espera o healthcheck, roda `./gradlew :tools:migrations:migrate` (Flyway) e só então sobe os serviços de negócio (`up -d --build --wait`). `-w` derruba tudo antes (`compose down`).
- Schema do banco é gerenciado pelo Flyway (migrations em `tools/`); os serviços usam `ddl-auto: validate`.
- Acesso ao banco: Postgres em `localhost:5432` (db `portfolio`, user/pass `postgres`) e pgAdmin em http://localhost:5050 (admin@portfolio.com / admin) — serviço `pgadmin` em `deployments/docker-compose.external.yml`, sobe junto com o `run.sh`; conexão `portfolio` pré-configurada via `deployments/pgadmin/servers.json` (pedirá a senha `postgres` no primeiro uso).
- Frontend: não precisa rodar separado — o build do `web-server` já embute o Angular. Para dev com hot-reload: `cd system/web-server/client && npm start` (porta 4200, chama o BFF em 8080).

## Convenções

- Kotlin 2.4.21, JVM target 24 (alinhado com `options.release = 24` do JavaCompile).
- Credenciais do datasource estão em `application.yml` de cada módulo — mover para variáveis de ambiente antes de produção.
