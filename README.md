# Enterprise DevSecOps & Progressive Delivery Platform

A production-style platform that answers: **Can an engineer safely take code from Git commit to production?**

It combines secure CI/CD, policy gates, deployment intelligence, progressive delivery, rollback simulation, service health, audit trails, and a polished React operations console.

## Quick start

Requirements: Docker Desktop with Compose.

```bash
./run.sh
```

Then open http://localhost:5173

API: http://localhost:8080
Health: http://localhost:8080/actuator/health
Prometheus: http://localhost:9090
Grafana: http://localhost:3000 (admin / admin)

Stop:

```bash
./stop.sh
```

## What is included

- Spring Boot 3.5 + Java 21 API
- React + Vite operations console
- Docker Compose local environment
- DevSecOps pipeline model: source, SAST, dependency, container, policy and deploy gates
- Progressive delivery with canary traffic stages and automated rollback decisioning
- Deployment risk scoring
- Service health and SLO-style indicators
- Audit/event timeline
- Prometheus metrics + Grafana provisioning
- GitHub Actions CI workflow
- Kubernetes/Argo Rollouts reference manifests
- Security policy examples
- One-command local startup

## Production architecture

```text
Developer -> GitHub -> CI -> Security Gates -> Policy Engine
                         |                         |
                         v                         v
                    Build Artifact ----------> Deployment
                                                   |
                                      +------------+------------+
                                      |                         |
                                   Canary                    Stable
                                      |                         |
                                      +------ Metrics ----------+
                                                   |
                                      Automated Promotion /
                                      Automated Rollback
                                                   |
                                        React Operations UI
                                                   |
                              Prometheus / Grafana / Audit Log
```

## API endpoints

- `GET /api/overview`
- `GET /api/pipelines`
- `GET /api/deployments`
- `GET /api/services`
- `GET /api/audit-events`
- `POST /api/deployments/{id}/promote`
- `POST /api/deployments/{id}/rollback`
- `POST /api/pipelines/{id}/rerun`
- `GET /actuator/health`
- `GET /actuator/prometheus`

## Production direction

The repository includes reference infrastructure for Kubernetes, Argo Rollouts, Prometheus, Grafana and GitHub Actions. The local profile uses deterministic in-memory demo data so the complete product can be evaluated without cloud credentials.

For production, connect the same interfaces to your Git provider, container registry, Kubernetes cluster, secret manager and managed observability stack.
