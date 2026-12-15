# Part 18: wrap-up of project 1 (order-api): ADRs, cost estimate, README, numbers you can trace

Series: Deploy Spring Boot to AWS (`deploy-spring-boot-aws`). Nothing here deploys anything. It gathers what the earlier parts left behind:

- `adr/`: five architecture decision records (Fargate, image tags, GitHub OIDC, one NAT gateway, health check on liveness).
- `README.order-api.md`: the README the `order-api` repository would have, with the architecture sketch.
- `estimate-cost.py`: monthly list price of the architecture, read from AWS's public price list files (`cost-output.txt` is one run, price lists published 2026-12-10 to 2026-12-14).
  The quantities (traffic through the NAT gateway, log volume, load balancer capacity units) are my assumptions at the top of the file, not measurements.
  Not included: free tier or credits, taxes, data transfer out to the internet, support plans.
- `trace-numbers.sh`: checks that every number quoted in the project story still exists in the sample output it came from (`trace-output.txt`).

Honest scope: no real AWS account was used in this series. The estimate is a list-price calculation, not a bill.

## Run

```bash
docker compose run --rm cost      # downloads about 380 MB of price lists the first time (kept in a Docker volume)
bash trace-numbers.sh             # needs the sibling demo folders of the tech-notes-demo repository
docker compose down -v            # removes the price list volume
```

On Git Bash for Windows set `MSYS_NO_PATHCONV=1` first.
