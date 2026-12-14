# Part 17: knowing whether order-api is alive: Actuator health probes and CloudWatch

Series: Deploy Spring Boot to AWS (`deploy-spring-boot-aws`). Spring Boot 4.1.2, Java 25, Redis 8.

Honest scope: **nothing here runs on real AWS.** Two parts:

- Real, run locally: a small `order-api` that depends on Redis. `try-it.sh` stops Redis and shows what `/actuator/health`, `/actuator/health/liveness` and `/actuator/health/readiness`
  answer, and prints one JSON log line of the app (`logging.structured.format.console: ecs`; "ecs" here is Elastic Common Schema, not Amazon ECS).
- Simulated with moto: `cloudwatch.sh` puts that log line into a log group with retention, writes a custom metric, creates an alarm and reads them back.
  Moto stores what it is given; it does not evaluate alarms and does not run Logs Insights queries, so it proves the API calls, not CloudWatch behaviour.

## Run

```bash
bash try-it.sh                                   # starts redis + app, stops Redis, prints status codes; writes app-log-line.json
docker compose --profile cloudwatch up --abort-on-container-exit --exit-code-from aws moto aws
docker compose --profile cloudwatch down -v
```

On Git Bash for Windows set `MSYS_NO_PATHCONV=1`. Captured outputs: `try-it-output.txt`, `cloudwatch-output.txt`. The first start downloads the Maven dependencies (a few minutes).

## Files

- `src/main/java/com/moc/orderapi/OrderApiApplication.java`: the app, `GET /orders/next` increments a number in Redis
- `src/main/resources/application.yml`: health groups, structured logging
- `compose.yaml`, `try-it.sh`, `cloudwatch.sh`

## Notes

- "readiness answered 200 again after about 0 seconds" means under one second at the precision of the script (it counts whole seconds).
- The alarm shows state `OK` right after creation in moto; I did not check what real CloudWatch shows.
