# ADR 0001: Run order-api on ECS Fargate, not on EC2

Status: accepted (parts 11 and 14)

## Context
order-api is one Spring Boot container. The team is one person. Part 11 ran it on an EC2 instance by hand; part 14 ran it on ECS.

## Decision
Use ECS on Fargate with 2 tasks of 0.5 vCPU and 1 GB each, behind an Application Load Balancer.

## Consequences
- No operating system to patch and no instance count to guess.
- Killing one task during the lab (HAProxy standing in for the ALB) failed 9 of 285 requests and the task took traffic again after 7 s (`14-ecs-fargate-alb/sample-output.txt`). Real ALB timings were not measured.
- The price of Fargate was not compared with an EC2 instance; `cost-output.txt` only shows the Fargate share of the estimate.
- Tasks in private subnets need a NAT gateway or VPC endpoints to reach ECR, Secrets Manager and CloudWatch (see ADR 0004).
