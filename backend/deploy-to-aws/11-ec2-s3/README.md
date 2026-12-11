# Lesson 11 (stage 4): EC2 and S3, running the first application on AWS

NOT the real AWS. Two parts:

1. `tryit` (moto + AWS CLI): simulates the S3, IAM and EC2 APIs: a bucket for the build, a role for EC2 that can only read that bucket, an instance profile, a key pair, a security group and `run-instances` with user-data. Moto only records the configuration, it does not create a virtual machine and does not run the user-data.
2. `virtual-machine` (Ubuntu 26.04): runs exactly the `user-data.sh` file in a container to check the commands that install OpenJDK 25, create the user `moc` and run the jar. This is not EC2: there is no systemd, no instance profile, and the jar is copied from a folder instead of downloaded from S3.

You need the jar `order-api-0.0.1-SNAPSHOT.jar` from the Docker lesson (`../04-docker-spring-boot/target/`); if it is not there, build it with `mvn package` in that folder, or use any Spring Boot jar that has `/health`.

## Run

```
docker compose up -d moto
docker compose --profile tryit run --rm tryit
docker compose --profile vm run --rm virtual-machine
docker compose down -v
```

Sample result: `sample-output.txt` (the date and time in the S3 listing is replaced with `<date time>`).
