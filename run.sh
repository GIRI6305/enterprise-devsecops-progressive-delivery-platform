#!/bin/sh
set -eu
cd "$(dirname "$0")"
command -v docker >/dev/null 2>&1 || { echo "Docker is required. Install Docker Desktop and rerun ./run.sh"; exit 1; }
docker compose up --build -d
echo ""
echo "============================================================"
echo "Enterprise DevSecOps Platform is running"
echo "Frontend : http://localhost:5173"
echo "API      : http://localhost:8080"
echo "Grafana  : http://localhost:3000  (admin/admin)"
echo "Prometheus: http://localhost:9090"
echo "============================================================"
