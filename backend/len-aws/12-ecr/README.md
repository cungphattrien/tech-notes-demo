# Part 12 (stage 4): ECR, pushing a Spring Boot Docker image to AWS

This is NOT real AWS. Three parts:

1. `setup-ecr.sh` (moto + AWS CLI): SIMULATES the ECR API: a repository with immutable tags and scan on push, a lifecycle policy, a login token, pushing the same tag twice. Moto stores no real image layers; the token moto generates does not work with ECR.
2. `push-image.sh`: pushes and pulls a REAL image (the order-api of `../04-docker-spring-boot`) through the local registry `localhost:5001` (Docker Distribution 3.1.4). This is not ECR, and this registry has NO immutable tags, scanning or lifecycle.
3. `workflow/ecr.yml` and `trust-policy-github.json`: a GitHub Actions template that pushes an image to ECR with OIDC. `actionlint` 1.7.12 confirms the workflow syntax is valid; the workflow has not run on GitHub and the trust policy has not been created on AWS (replace `<ACCOUNT_ID>`, `<ORG>`, `<REPO>`).

Needs the jar `../04-docker-spring-boot/target/order-api-0.0.1-SNAPSHOT.jar` (build it with `mvn package` in that folder).

## Run

```
docker compose up -d moto registry
docker compose --profile setup run --rm setup
sh push-image.sh   # or just: sh run.sh runs everything and cleans up
docker compose down -v
```

Sample result: `sample-output.txt` (the `sha-...` tag comes from the current commit of the demo repo, so it differs each time).
