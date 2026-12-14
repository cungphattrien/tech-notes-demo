# Part 16: deploy to ECS from GitHub Actions with OIDC, and roll back

What this folder shows: a GitHub Actions workflow that builds the `order-api` image, pushes it to ECR and deploys it to the ECS service
from part 14, signing in to AWS with OIDC (no access keys stored in GitHub).

Honest scope: **GitHub Actions and AWS are not run here.** What runs locally is what can be checked without them:

- `actionlint` checks the workflow syntax (good file passes, `bad-example/deploy-wrong.yml` fails on a typo).
- `check-trust.sh` shows which OIDC `sub` claims a trust policy pattern accepts and which it rejects (simulation of the string match, not of AWS STS).
- `render-task-definition.sh` does with `jq` what the render action does: swap the image, show the diff.
- `deploy-rollback.sh` calls the ECS API on moto (a simulator) to register revision 2, point the service at it, and point it back. Moto starts no tasks.

## Files

- `workflow/deploy.yml`: copy to `.github/workflows/deploy.yml` in the `order-api` repository
- `trust-policy-github.json`, `deploy-role-policy.json`: the IAM role the workflow assumes
- `task-definition.json`: the task definition from part 14
- `bad-example/deploy-wrong.yml`: workflow with a typo in a step id, for actionlint

## Run

```
docker compose --profile lint run --rm actionlint workflow/deploy.yml
docker compose --profile lint run --rm actionlint bad-example/deploy-wrong.yml
bash check-trust.sh
bash render-task-definition.sh
docker compose --profile setup up --abort-on-container-exit --exit-code-from setup
docker compose --profile setup down -v
```

Needs Docker. Captured outputs: `actionlint-output.txt`, `check-trust-output.txt`, `render-output.txt`, `setup-output.txt`.
