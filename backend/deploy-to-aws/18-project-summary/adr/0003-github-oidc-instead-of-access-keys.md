# ADR 0003: GitHub Actions signs in to AWS with OIDC

Status: accepted (parts 12 and 16)

## Context
The deploy workflow needs AWS permissions. A long-lived access key in GitHub Secrets is valid until someone rotates it.

## Decision
The workflow assumes an IAM role through OIDC. The trust policy matches `aud` and one exact `sub`: pushes to `main` of this repository only. The role may register task definitions, pass the two task roles, and update the one service.

## Consequences
- Nothing long-lived to leak; the token is valid for one run.
- A `sub` pattern ending in `:*` would let any branch or pull request deploy (`16-cd-oidc-ecs/check-trust-output.txt`).
- Repositories created after 2026-07-15 emit a different `sub` format (with owner and repository ids); the trust policy must match the format the repository really uses.
- The workflow itself was checked with actionlint but never ran on GitHub.
