# Part 13 (stage 4): RDS and Secrets Manager, getting the database password into a container safely

This is NOT real AWS. Two parts:

1. `setup-aws.sh` (moto + AWS CLI): SIMULATES RDS (a private DB instance with `--manage-master-user-password`) and Secrets Manager (a secret holding the database connection details). Moto creates no real database and rotates no real password; the `available` status is moto's answer.
2. `db` (PostgreSQL 17 in Docker, REAL) plays the database RDS would provide. Two images connect to it: `Dockerfile.correct` fetches the password from the secret at startup (the image holds no password), `Dockerfile.wrong` writes the password into the image with ARG/ENV for comparison.

In `app-correct`, the AWS key `test` is only a dummy pointing at moto; on real AWS the permission to read the secret comes from the task's or instance's IAM role, with no access key at all.

## Run

```
sh run.sh        # needs docker; generates a random password at run time; removes containers and images when done
```

Sample result: `sample-output.txt`.
