# Lesson 9 (stage 4): AWS for beginners, opening an account, cost alerts and IAM

This is a SIMULATION, not the real AWS. `motoserver/moto` fakes the AWS API on your machine, and `amazon/aws-cli` calls into it. The folder only illustrates the IAM principle of least privilege: one user may only read one S3 bucket, tries to read (allowed), write (AccessDenied) and call IAM (AccessDenied).

Nothing here replaces opening a real AWS account, turning on MFA or creating a real AWS Budget; those steps are only described in the post.

## Run

```
docker compose up -d moto
docker compose --profile tryit run --rm tryit
docker compose down -v
```

Moto skips permission checks for the first `INITIAL_NO_AUTH_ACTION_COUNT` commands (5 here, exactly the preparation commands in `try-it.sh`), then checks signatures and IAM policies. If you add or remove preparation commands you must change this number. A sample result is in `sample-output.txt`.
