# Part 14: ECS Fargate behind an ALB

Two separate things, kept apart on purpose:

1. **Simulation (moto + AWS CLI)**: `setup-ecs.sh` builds the network, ALB, target group (type `ip`), listener, ECS cluster, task definition (`task-definition.json`) and a service with 2 tasks. Moto stores the configuration and answers the API. It starts no containers and forwards no traffic, and it does not return the grace period or the rolling update settings in `describe-services`.
2. **Real lab (Docker + HAProxy)**: two `order-api` containers behind HAProxy, a stand-in for the ALB with the same health check numbers. `try-it.sh` measures startup time, round-robin, the failover window when one task is killed, and the time to rejoin.

No real AWS account is used.

## Run

```sh
# 1. the simulation
docker compose up -d moto
docker compose --profile setup run --rm setup
docker compose down -v

# 2. the real lab (builds the image from ../05-docker-multi-stage, a few minutes the first time)
bash try-it.sh
docker compose --profile lab down -v
```

Output of the lab: `sample-output.txt`. Output of the simulation: `setup-output.txt`.
