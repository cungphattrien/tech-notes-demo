# ADR 0005: The load balancer health check asks liveness, not readiness

Status: accepted (parts 14 and 17)

## Context
ECS replaces tasks that fail the load balancer's health check. A readiness check that includes Redis fails on every task when Redis is down, and replacing tasks does not fix Redis.

## Decision
The target group and the container health check call `/actuator/health/liveness` (no external systems). Readiness includes Redis and is for tooling and people. User-visible failures are caught by an alarm on target 5xx responses.

## Consequences
- During a Redis outage the lab app answered liveness 200, readiness 503 and `/orders/next` 500, and recovered by itself in under a second once Redis returned (`17-cloudwatch-actuator/try-it-output.txt`).
- The load balancer keeps sending requests to a task that cannot serve them, so users get 500 instead of a fast failure. Accepted because the alternative is a replace-tasks loop during the outage.
- Not tried on a real ALB and ECS.
