# ADR 0004: One NAT gateway for both private subnets

Status: accepted for a quiet service; revisit before production traffic

## Context
Tasks run in private subnets (`assignPublicIp=DISABLED`) and must reach ECR, Secrets Manager and CloudWatch Logs.

## Decision
One NAT gateway in one public subnet serves both private subnets.

## Consequences
- At list price the NAT gateway (43.37 USD a month) costs almost as much as the two Fargate tasks together (44.98 USD) in the estimate in `cost-output.txt`, which assumes 5 GB of traffic through it.
- It is a single point of failure for outbound traffic: if its availability zone is down, tasks in the other zone cannot pull images or read secrets. One NAT gateway per zone removes that and doubles the hourly cost.
- VPC endpoints for ECR, S3, Secrets Manager and CloudWatch Logs are an alternative. They were not priced or tried.
