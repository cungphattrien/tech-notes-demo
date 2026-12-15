# ADR 0002: Tag images with the commit and keep tags immutable

Status: accepted (parts 12 and 16)

## Context
A deploy must be repeatable, and a rollback must be able to find the previous image.

## Decision
Every image is tagged `sha-<commit>`; the ECR repository has tag immutability on. `latest` is never deployed. The task definition lives in the repository and only its `image` field changes per deploy.

## Consequences
- Revision N of the task definition always points at one image, so rolling back is pointing the service at revision N-1 (`16-cd-oidc-ecs/deploy-rollback.sh`, simulated on moto).
- A lifecycle policy that expires old images can delete the image a rollback needs: keep at least the last few versions.
- Rolling the application back does not roll the database back: schema changes must be backward compatible with the previous version.
