#!/usr/bin/env bash
set -euo pipefail

cd "$(dirname "$0")"

echo "==> Building jars with Gradle"
./gradlew bootJar

echo "==> Building docker images"
docker build -t asset-admin:latest system/asset-admin
docker build -t transaction-admin:latest system/transaction-admin
docker build -t web-server:latest system/web-server
docker build -t holding-admin:latest system/holding-admin
docker build -t price-admin:latest system/price-admin
docker build -t portfolio-admin:latest system/portfolio-admin
docker build -t ca-admin:latest system/ca-admin

echo "==> Done. Images:"
docker images | grep -E 'asset-admin|transaction-admin|web-server|holding-admin|price-admin|portfolio-admin|ca-admin' || true
