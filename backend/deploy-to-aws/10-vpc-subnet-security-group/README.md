# Lesson 10 (stage 4): VPC, subnet and security group

A SIMULATION, not the real AWS. `motoserver/moto` fakes the EC2 API and `amazon/aws-cli` calls into it to build the network structure of `order-api`: VPC 10.0.0.0/16, one public subnet, two private subnets, an internet gateway, two route tables and three security groups chained together (internet -> ALB -> app -> database).

Moto checks CIDRs (a subnet outside the VPC or overlapping another one is rejected) but does NOT forward packets: it does not prove whether a machine in a private subnet can reach the internet, it only shows the configuration you create and how to read it back.

## Run

```
docker compose up -d moto
docker compose --profile tryit run --rm tryit
docker compose down -v
```

Sample result: `sample-output.txt` (the igw id is replaced with `igw-xxxx` because moto generates it randomly).
