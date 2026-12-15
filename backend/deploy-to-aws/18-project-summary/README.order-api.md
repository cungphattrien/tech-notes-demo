# order-api

Order API of a small coffee shop (illustrative). One Spring Boot 4 service with PostgreSQL and Redis, deployed to AWS ECS Fargate.

## Architecture

```
 client --HTTPS--> Route 53 (alias) --> ALB (ACM certificate)
                                          |
                          +---------------+---------------+
                          v                               v
                  ECS task (AZ a)                 ECS task (AZ b)      private subnets
                          \                               /
                           +-----> RDS PostgreSQL <------+            (one instance, single AZ)
                           +-----> Redis (ElastiCache: not built or priced in this series)
 outbound (ECR, Secrets Manager, CloudWatch): NAT gateway
```

## Run it locally

    docker compose up --build        # app on http://localhost:8081, PostgreSQL and Redis included
    curl http://localhost:8081/actuator/health/readiness

## Deploy

Merging into `main` runs `.github/workflows/deploy.yml`: build the image, tag it `sha-<commit>`, push to ECR, register a new task definition revision, update the service and wait for it to be stable. Rollback: point the service at the previous revision.

## Decisions

See `adr/`. Cost estimate and its assumptions: `cost-output.txt` and `estimate-cost.py`.

## What is not done (yet)

- No real AWS account was used: AWS parts were simulated (moto) or reasoned from documentation.
- No load test, no multi-AZ database, no autoscaling, no WAF.
