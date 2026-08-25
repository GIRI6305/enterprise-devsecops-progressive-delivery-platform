# Operations Guide

## Local

Run `./run.sh`.

## Progressive delivery

A deployment begins in canary mode. Traffic is advanced only after safety gates remain green. Rollback is available from the UI and is recorded in the audit timeline.

## Security gates

The reference policy blocks production promotion when critical vulnerabilities exist, test pass rate is below 95%, error rate exceeds 1%, or required approval is absent.

## Observability

Prometheus scrapes Spring Boot Actuator metrics. Grafana is preconfigured with a platform dashboard.

## Production

Replace local demo data with live Git provider, registry, Kubernetes, policy and telemetry adapters. Keep secrets in the cloud secret manager and never commit credentials.
