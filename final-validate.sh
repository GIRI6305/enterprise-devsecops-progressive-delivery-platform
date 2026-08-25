#!/bin/bash

set -u

ROOT="$(pwd)"

echo "============================================================"
echo " ENTERPRISE DEVSECOPS PLATFORM"
echo " FINAL VALIDATION"
echo "============================================================"

fail() {
  echo
  echo "============================================================"
  echo "VALIDATION FAILED"
  echo "============================================================"
  echo "$1"
  echo "============================================================"
  exit 1
}

echo
echo "[1/10] Project structure"
test -f "$ROOT/docker-compose.yml" || fail "docker-compose.yml missing"
test -d "$ROOT/backend" || fail "backend directory missing"
test -d "$ROOT/frontend" || fail "frontend directory missing"
echo "PASS"

echo
echo "[2/10] Java + Maven"
java -version
mvn -version
echo "PASS"

echo
echo "[3/10] Backend tests"
cd "$ROOT/backend"
mvn clean verify || fail "Backend tests/build failed"
cd "$ROOT"
echo "PASS"

echo
echo "[4/10] Frontend build"
cd "$ROOT/frontend"
npm install --no-audit --no-fund || fail "npm install failed"
npm run build || fail "Frontend build failed"
cd "$ROOT"
echo "PASS"

echo
echo "[5/10] Docker Engine"

if ! docker info >/dev/null 2>&1; then
  echo "Docker Desktop is not running."
  echo "Opening Docker Desktop..."

  open -a Docker >/dev/null 2>&1 || fail "Could not open Docker Desktop"

  echo "Waiting for Docker Engine..."

  READY=0

  for i in $(seq 1 60); do
    if docker info >/dev/null 2>&1; then
      READY=1
      break
    fi
    sleep 2
  done

  [ "$READY" = "1" ] || fail "Docker Engine did not become available"
fi

echo "PASS"

echo
echo "[6/10] Cleaning previous containers"

docker compose down --remove-orphans >/dev/null 2>&1 || true

echo "PASS"

echo
echo "[7/10] Building containers"

docker compose build || fail "Docker build failed"

echo "PASS"

echo
echo "[8/10] Starting platform"

docker compose up -d || fail "Docker Compose failed to start"

echo "Waiting for services..."

sleep 5

docker compose ps

echo
echo "[9/10] Service health"

echo
echo "Backend"

BACKEND_READY=0

for i in $(seq 1 30); do
  if curl -fsS http://localhost:8080/actuator/health >/dev/null 2>&1; then
    BACKEND_READY=1
    break
  fi
  sleep 2
done

[ "$BACKEND_READY" = "1" ] || {
  docker compose logs --tail=100 backend
  fail "Backend health check failed"
}

echo "PASS"

echo
echo "Frontend"

curl -fsS http://localhost:5173/ >/dev/null 2>&1 || {
  docker compose logs --tail=100 frontend
  fail "Frontend health check failed"
}

echo "PASS"

echo
echo "Prometheus"

curl -fsS http://localhost:9090/-/healthy >/dev/null 2>&1 || {
  docker compose logs --tail=100 prometheus
  fail "Prometheus health check failed"
}

echo "PASS"

echo
echo "Grafana"

curl -fsS http://localhost:3000/api/health >/dev/null 2>&1 || {
  docker compose logs --tail=100 grafana
  fail "Grafana health check failed"
}

echo "PASS"

echo
echo "[10/10] Git validation"

git diff --check || fail "Git whitespace check failed"

git status --short

git add -A

if ! git diff --cached --quiet; then
  git commit -m "chore: final enterprise devsecops validation"
fi

git push origin main || fail "GitHub push failed"

echo
echo "============================================================"
echo " ENTERPRISE DEVSECOPS PLATFORM"
echo " FINAL VALIDATION COMPLETE"
echo "============================================================"
echo
echo "Backend tests       : PASS"
echo "Frontend build      : PASS"
echo "Docker build        : PASS"
echo "Docker runtime      : PASS"
echo "Backend             : PASS"
echo "Frontend            : PASS"
echo "Prometheus          : PASS"
echo "Grafana             : PASS"
echo "Git integrity       : PASS"
echo "GitHub              : PASS"
echo
echo "Frontend   : http://localhost:5173"
echo "Backend    : http://localhost:8080"
echo "Grafana    : http://localhost:3000"
echo "Prometheus : http://localhost:9090"
echo
echo "============================================================"
